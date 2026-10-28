package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.RandomUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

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
     * {@code false} is returned when {@code attempts} is not positive, the slot is not one of the
     * player's hive slots or holds no bee, the jelly is not in the player's inventory, or the stack
     * holds fewer than {@code attempts} jellies.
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
        if (slot.getBee() == null) {
            return false;
        }

        Map<Rarity, List<BeeDefinition>> beesByRarity = gameObjectService.getAllDefinitions(BeeDefinition.class)
                .stream()
                .collect(Collectors.groupingBy(BeeDefinition::getRarity));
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
        long maxAttempts = attempts.toLong();
        long spent = maxAttempts;
        Map<Rarity, Double> finalPool = probabilities;

        Rarity requiredRarity = rollSettings.getRequiredRarity();
        if (requiredRarity != null) {
            Map<Rarity, Double> successPool = new EnumMap<>(Rarity.class);
            Map<Rarity, Double> failurePool = new EnumMap<>(Rarity.class);
            probabilities.forEach((rarity, probability) ->
                    (rarity.compareTo(requiredRarity) >= 0 ? successPool : failurePool).put(rarity, probability));

            double total = sum(probabilities);
            double successChance = total > 0 ? sum(successPool) / total : 0;
            long trials = trialsUntilSuccess(successChance);
            if (trials <= maxAttempts) {
                spent = trials;
                finalPool = successPool;
            } else {
                finalPool = failurePool;
            }
        }

        Rarity rarity = new WeightedRandomPicker<>(finalPool).pick();
        Bee bee = gameObjectService.create(RandomUtils.choice(beesByRarity.get(rarity)));
        bee.setXp(slot.getBee().getXp());
        slot.setBee(bee);

        playerService.takeItem(simulatorPlayer, royalJelly, new BigNumber(spent));
        return true;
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

}
