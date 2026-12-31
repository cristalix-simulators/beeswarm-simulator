package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.RandomUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import lombok.extern.slf4j.Slf4j;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
public class RoyalJellyService {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;

    public RoyalJellyService(BeeSwarmPlayerService playerService, GameObjectService gameObjectService) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
    }

    /**
     * Spends royal jelly from the player's inventory to re-roll the bee in one of the player's hive slots.
     *
     * Equivalent to rolling one jelly at a time and stopping once the bee's rarity is at least
     * {@code rollSettings.requiredRarity}, but computed in constant time instead of per roll:
     *
     * <pre>
     * attempts = floor(quantity)
     * p        = weight(rarity >= requiredRarity) / weight(all)
     * trials   = geometric(p)                 // rolls until the first success
     * if trials <= attempts:
     *     spent = trials,   rarity = weighted pick over rarities >= requiredRarity
     * else:
     *     spent = attempts, rarity = weighted pick over rarities <  requiredRarity
     * bee = random bee of that rarity, keeping the previous bee's xp
     * </pre>
     *
     * Only the final roll is materialized, since every earlier roll is overwritten. Without a
     * required rarity every jelly is spent and the bee is a single weighted pick.
     *
     * Only the jellies actually rolled are taken from the inventory stack. Rarities without any
     * configured bee are skipped so the remaining weights still apply. Nothing changes and
     * {@code false} is returned when {@code attempts} is not positive, the slot holds no bee, or
     * the stack holds fewer than {@code attempts} jellies.
     *
     * @param simulatorPlayer the player using the jelly
     * @param slot            the hive slot whose bee is re-rolled
     * @param royalJelly      the royal jelly stack from the player's inventory
     * @param rollSettings    when to stop rolling
     * @param quantity        the maximum number of jellies to spend
     * @return whether the bee was re-rolled
     */
    public boolean rollJelly(BeeSwarmPlayer simulatorPlayer,
                             HiveSlot slot,
                             RoyalJelly royalJelly,
                             RoyalJellyRollSettings rollSettings,
                             BigNumber quantity) {
        BigNumber attempts = quantity.floor();
        if (attempts.lessThanOrEqual(BigNumber.ZERO)) {
            return false;
        }
        if (royalJelly.getQuantity().lessThan(attempts)) {
            return false;
        }
        Bee previousBee = slot.getBee();
        if (previousBee == null) {
            return false;
        }

        Map<Rarity, List<BeeDefinition>> beesByRarity = getBeesByRarity();
        Map<Rarity, Double> probabilities = getRollableProbabilities(royalJelly, beesByRarity);
        long maxAttempts = attempts.toLong();
        long spent = maxAttempts;
        Map<Rarity, Double> finalPool = probabilities;

        Rarity requiredRarity = rollSettings.getRequiredRarity();
        if (requiredRarity != null) {
            Map<Rarity, Double> successPool = new EnumMap<>(Rarity.class);
            Map<Rarity, Double> failurePool = new EnumMap<>(Rarity.class);
            split(probabilities, requiredRarity, successPool, failurePool);

            long trials = trialsUntilSuccess(successChance(probabilities, successPool));
            if (trials <= maxAttempts) {
                spent = trials;
                finalPool = successPool;
            } else {
                finalPool = failurePool;
            }
        }

        Rarity rarity = new WeightedRandomPicker<>(finalPool).pick();
        Bee bee = gameObjectService.create(RandomUtils.choice(beesByRarity.get(rarity)));
        bee.setXp(previousBee.getXp());
        slot.setBee(bee);

        playerService.takeItem(simulatorPlayer, royalJelly, new BigNumber(spent));

        log.info("Rolled royal jelly. playerId={}, jelly={}, spent={}, maxAttempts={}, requiredRarity={}, from={}, to={}",
                simulatorPlayer.getId(), royalJelly.getName(), spent, maxAttempts, requiredRarity,
                previousBee.getName(), bee.getName());
        NotificationService.success(simulatorPlayer, "§aПчела %s§a превратилась в %s§a! Потрачено желе: %s",
                previousBee.getDisplayNameColor() + previousBee.getDisplayName(),
                bee.getDisplayNameColor() + bee.getDisplayName(),
                spent);
        return true;
    }

    /**
     * Computes the exact outcome of {@link #rollJelly} without rolling: the chance of the final bee
     * being of each rarity, and the expected number of jellies spent.
     *
     * With {@code N = floor(quantity)} attempts and a per-roll success chance {@code s}, the roll
     * succeeds with {@code P = 1 - (1 - s)^N}. Then a rarity at or above the required one has
     * chance {@code P * w / weight(success)}, a rarity below it {@code (1 - P) * w / weight(failure)},
     * and the expected spend is {@code P / s}, the mean of a geometric distribution truncated at
     * {@code N}. Without a required rarity every jelly is spent and each rarity has chance
     * {@code w / weight(all)}.
     *
     * @return the preview, empty probabilities and zero spent when {@code quantity} is not positive
     */
    public Preview preview(RoyalJelly royalJelly, RoyalJellyRollSettings rollSettings, BigNumber quantity) {
        BigNumber attempts = quantity.floor();
        if (attempts.lessThanOrEqual(BigNumber.ZERO)) {
            return new Preview(new EnumMap<>(Rarity.class), 0);
        }

        Map<Rarity, Double> probabilities = getRollableProbabilities(royalJelly, getBeesByRarity());
        long maxAttempts = attempts.toLong();
        Map<Rarity, Double> result = new EnumMap<>(Rarity.class);

        Rarity requiredRarity = rollSettings == null ? null : rollSettings.getRequiredRarity();
        if (requiredRarity == null) {
            double total = sum(probabilities);
            probabilities.forEach((rarity, weight) -> result.put(rarity, total > 0 ? weight / total : 0));
            return new Preview(result, maxAttempts);
        }

        Map<Rarity, Double> successPool = new EnumMap<>(Rarity.class);
        Map<Rarity, Double> failurePool = new EnumMap<>(Rarity.class);
        split(probabilities, requiredRarity, successPool, failurePool);

        double successChance = successChance(probabilities, successPool);
        double totalSuccess;
        double expectedSpent;
        if (successChance >= 1) {
            totalSuccess = 1;
            expectedSpent = 1;
        } else if (successChance <= 0) {
            totalSuccess = 0;
            expectedSpent = maxAttempts;
        } else {
            // 1 - (1 - s)^N, computed without losing precision for small s
            totalSuccess = -Math.expm1(maxAttempts * Math.log1p(-successChance));
            expectedSpent = totalSuccess / successChance;
        }

        double successWeight = sum(successPool);
        double failureWeight = sum(failurePool);
        double totalFailure = 1 - totalSuccess;
        successPool.forEach((rarity, weight) ->
                result.put(rarity, successWeight > 0 ? totalSuccess * weight / successWeight : 0));
        failurePool.forEach((rarity, weight) ->
                result.put(rarity, failureWeight > 0 ? totalFailure * weight / failureWeight : 0));
        return new Preview(result, expectedSpent);
    }

    private Map<Rarity, List<BeeDefinition>> getBeesByRarity() {
        return gameObjectService.getAllDefinitions(BeeDefinition.class)
                .stream()
                .collect(Collectors.groupingBy(BeeDefinition::getRarity));
    }

    /**
     * @return the jelly's rarity weights, without rarities that no configured bee has
     */
    private static Map<Rarity, Double> getRollableProbabilities(RoyalJelly royalJelly,
                                                                Map<Rarity, List<BeeDefinition>> beesByRarity) {
        Map<Rarity, Double> probabilities = new EnumMap<>(Rarity.class);
        royalJelly.getProbabilities().forEach((rarity, probability) -> {
            if (beesByRarity.containsKey(rarity)) {
                probabilities.put(rarity, probability);
            }
        });
        if (probabilities.isEmpty()) {
            throw new IllegalStateException(
                    "No bees match the rarities of royal jelly: %s".formatted(royalJelly.getName()));
        }
        return probabilities;
    }

    private static void split(Map<Rarity, Double> probabilities,
                              Rarity requiredRarity,
                              Map<Rarity, Double> successPool,
                              Map<Rarity, Double> failurePool) {
        probabilities.forEach((rarity, probability) ->
                (rarity.compareTo(requiredRarity) >= 0 ? successPool : failurePool).put(rarity, probability));
    }

    private static double successChance(Map<Rarity, Double> probabilities, Map<Rarity, Double> successPool) {
        double total = sum(probabilities);
        return total > 0 ? sum(successPool) / total : 0;
    }

    /**
     * Samples the geometric distribution: the number of independent rolls, each succeeding with
     * {@code successChance}, up to and including the first success. Inverse transform sampling:
     * {@code ceil(ln(u) / ln(1 - p))} for uniform {@code u} in (0, 1].
     *
     * @return the trial count, or {@link Long#MAX_VALUE} when success is impossible
     */
    private static long trialsUntilSuccess(double successChance) {
        if (successChance >= 1) {
            return 1;
        }
        if (successChance <= 0) {
            return Long.MAX_VALUE;
        }
        double u = 1 - ThreadLocalRandom.current().nextDouble();
        double trials = Math.ceil(Math.log(u) / Math.log1p(-successChance));
        return Math.max(1, (long) trials);
    }

    private static double sum(Map<Rarity, Double> probabilities) {
        return probabilities.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /**
     * @param probabilities chance of the final bee being of each rarity, within [0, 1]
     * @param expectedSpent expected number of jellies spent
     */
    public record Preview(Map<Rarity, Double> probabilities, double expectedSpent) {
    }

}
