package dev.matswuuu.beeswarm.item.jelly;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.payload.hive.jelly.JellyUsageSettings;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.distribution.GeometricDistribution;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class JellyManager {

    BeeService beeService;
    EggManager eggManager;

    public double getTransformProbability(User gamePlayer, Jelly jelly, Rarity rarity) {
        var baseProbability = jelly.getChances().get(rarity);
        // todo: add luck usage
        return baseProbability;
    }

    public double getGiftedProbability(User gamePlayer, Jelly jelly) {
        return jelly.getGiftedChance();
    }

    private Map<String, Boolean> getDiscoveredBees(Rarity bestRarity, int max) {
        var discoveredBees = new HashMap<String, Boolean>();
        var filtered = beeService.getBeeTypes().stream()
                .filter(b -> b.getRarity().ordinal() <= bestRarity.ordinal())
                .collect(Collectors.toList());
        if (!filtered.isEmpty()) {
            Collections.shuffle(filtered);
            var maxDiscoveredBess = Math.min(filtered.size(), max);

            for (var i = 0; i < maxDiscoveredBess; i++) {
                discoveredBees.put(filtered.get(i).getName(), false);
            }
        }
        return discoveredBees;
    }

    public int transformBee(User gamePlayer, Bee bee, Jelly jelly, int amount,
                            JellyUsageSettings settings) {
        var beeList = gamePlayer.getBees();
        if (!jelly.getAvailableRarities().contains(bee.getBeeType().getRarity())) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_HIVE_CAN_NOT_USE_ON_EVENT_TYPE);
            return 0;
        }

        var requiredRarity = settings.getRequiredRarity();
        var requireGifted = settings.isRequireGifted();

        var remainingAmount = amount;
        Rarity bestRarity = null;
        boolean gifted = false;

        for (var e : jelly.getChances().entrySet()) {
            if (remainingAmount <= 0) break;

            var rarity = e.getKey();
            var probabilityPerUnit = getTransformProbability(gamePlayer, jelly, rarity);

            // Fallback rarity
            if (bestRarity == null) {
                bestRarity = rarity;
            }

            // 1 is when probability = 1
            var attemptsToRarity = Math.max(1, new GeometricDistribution(probabilityPerUnit).sample());
            if (attemptsToRarity > remainingAmount) { // All attempts reached
                remainingAmount = 0;
                continue;
            }

            remainingAmount -= attemptsToRarity;

            if (requireGifted) {
                var giftedProbability = getGiftedProbability(gamePlayer, jelly);
                var attemptsToGifted = new GeometricDistribution(giftedProbability).sample();
                if (attemptsToGifted > remainingAmount) continue;
                gifted = true;
            } else {
                gifted = Math.random() <= jelly.getGiftedChance();
            }

            // Fallback rarity
            if (bestRarity.ordinal() < rarity.ordinal()) {
                bestRarity = rarity;
            }

            if (rarity.ordinal() >= requiredRarity.ordinal()) break;
        }

        var transformedBee = eggManager.transform(bestRarity, gamePlayer, bee, gifted);


        // Maybe add giftedness roll
        var discoveredBees = getDiscoveredBees(bestRarity, amount);
        discoveredBees.put(transformedBee.getBeeType().getName(), transformedBee.isGifted());
        discoveredBees.forEach(beeList::addDiscoveredBee);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.FEED_TREAT_TO_BEE,
                jelly.getName(), amount).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                beeList.getDiscoveredBees() - discoveredBees.size()).callEvent();

        var usedAmount = amount - remainingAmount;
        log.info("Transformed bee with index '{}' for player '{}' from '{} (gifted: {})' into '{} (gifted: {})' in {} tries. Jelly {}, settings: {}",
                gamePlayer.getBees().indexOf(transformedBee),
                gamePlayer.getId(),
                bee.getBeeType().getName(), bee.isGifted(),
                transformedBee.getBeeType().getName(), transformedBee.isGifted(),
                usedAmount,
                jelly.getName(),
                settings
        );

        return usedAmount;
    }

}
