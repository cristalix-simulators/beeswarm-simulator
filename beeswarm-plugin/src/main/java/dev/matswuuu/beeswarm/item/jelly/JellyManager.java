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
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.util.I18n;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang3.RandomUtils;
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
    QuestService questService;
    EggManager eggManager;

    public double getTransformProbability(User gamePlayer, Jelly jelly, Rarity rarity) {
        var baseProbability = jelly.getChances().get(rarity);
        // todo: add luck usage
        return baseProbability;
    }

    public double getGiftedProbability(User gamePlayer, Jelly jelly) {
        return jelly.getGiftedChance();
    }

    private int getGuaranteedRequired(User gamePlayer, Jelly jelly, Rarity rarity) {
        var probability = getTransformProbability(gamePlayer,  jelly, rarity);
        return (int) (1 / probability);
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

    private Rarity getNext(Jelly jelly, Rarity currentRarity) {
        return jelly.getChances().lowerKey(currentRarity);
    }

    public int transformBee(User gamePlayer, Bee bee, Jelly jelly, int amount,
                            JellyUsageSettings settings) {
        var beeList = gamePlayer.getBees();
        if (!jelly.getAvailableRarities().contains(bee.getBeeType().getRarity())) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_HIVE_CAN_NOT_USE_ON_EVENT_TYPE);
            return 0;
        }

        var rarities = new ArrayList<>(jelly.getChances().sequencedKeySet());
        var usedAmount = 0;
        Rarity bestRarity = null;
        var gifted = RandomUtils.nextDouble(0, 1) <= getGiftedProbability(gamePlayer, jelly);

        Collections.reverse(rarities);
        for (var rarity : rarities) {
            var required = getGuaranteedRequired(gamePlayer, jelly, rarity);
            if (amount >= required) {
                bestRarity = rarity;
            }
        }

        assert bestRarity != null;
        usedAmount += getGuaranteedRequired(gamePlayer, jelly, bestRarity);

        if (!settings.test(bestRarity, gifted)) {
            for (var i = usedAmount; i < amount; i++) {
                usedAmount++;

                gifted = RandomUtils.nextDouble(0, 1) <= getGiftedProbability(gamePlayer, jelly);
                if (settings.test(bestRarity, gifted)) {
                    break;
                }

                var nextRarity = getNext(jelly, bestRarity);
                if (nextRarity != null) {
                    var chance = getTransformProbability(gamePlayer, jelly, nextRarity);
                    if (RandomUtils.nextDouble(0, 1) < chance) {
                        bestRarity = nextRarity;
                    }
                }

                if (settings.test(bestRarity, gifted)) {
                    break;
                }
            }
        }

        var transformedBee = eggManager.transform(bestRarity, gamePlayer, bee, gifted);

        // Maybe add giftedness roll
        var discoveredBees = getDiscoveredBees(bestRarity, amount);
        discoveredBees.put(transformedBee.getBeeType().getName(), transformedBee.isGifted());
        discoveredBees.forEach(beeList::addDiscoveredBee);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.FEED_TREAT_TO_BEE,
                jelly.getName(), amount).callEvent();
        questService.updateProgress(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE);

        log.info("Transformed bee with index '{}' for player '{}' from '{} (gifted: {})' into '{} (gifted: {})' in {} tries. Jelly {}, settings: {}",
                gamePlayer.getBees().indexOf(transformedBee),
                gamePlayer.getId(),
                bee.getBeeType().getName(), bee.isGifted(),
                transformedBee.getBeeType().getName(), transformedBee.isGifted(),
                usedAmount,
                jelly.getName(),
                settings
        );

        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                I18n.of(I18N.BEESWARM_ITEM_JELLY_TRANSFORMED,
                        bee.getFullName(), transformedBee.getFullName(), NumberFormatter.simple(usedAmount))
        );

        return usedAmount;
    }

}
