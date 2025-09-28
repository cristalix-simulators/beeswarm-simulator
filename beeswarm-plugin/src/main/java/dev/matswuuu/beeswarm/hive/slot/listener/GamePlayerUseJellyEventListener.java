
package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.entity.bee.BeeRarity;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUseJellyEventListener {

    EggManager eggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Jelly> event) {
        var gamePlayer = event.getGamePlayer();
        var index = event.getIndex();

        var jelly = event.getItem();
        var amount = Math.abs(event.getAmount());
        var data = event.getData();
        var rarityRequired = BeeRarity.valueOf(data.readString());
        var giftedRequired = data.readBoolean();

        var bees = gamePlayer.getBees();
        var bee = bees.get(index);
        if (!jelly.getAvailableRarities().contains(bee.getBeeType().getRarity())) {
            event.setAmount(0);
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_HIVE_CAN_NOT_USE_ON_EVENT_TYPE);
            return;
        }

        var discoveredBees = bees.getDiscoveredBees();

        jellyRoll: {
            for (var i = 1; i <= amount; i++) {
                var rolledRarity = jelly.getRarityProbabilityMap().get();
                var isGifted = RandomUtils.nextDouble(0, 1) < jelly.getGiftedChance();

                var beeType = eggManager.getRandomBeeType(rolledRarity);
                bees.addDiscoveredBee(beeType.getName(), isGifted);

                if (rolledRarity.ordinal() >= rarityRequired.ordinal() && (!giftedRequired || isGifted)) {
                    amount = i;
                    var transformedBee = eggManager.transform(rolledRarity, gamePlayer, index, bee, isGifted);
                    bees.addDiscoveredBee(transformedBee.getBeeType().getName(), transformedBee.isGifted());
                    break jellyRoll;
                }
            }

            var rolledRarity = jelly.getRarityProbabilityMap().get();
            var isGifted = RandomUtils.nextDouble(0, 1) < jelly.getGiftedChance();
            var transformedBee = eggManager.transform(rolledRarity, gamePlayer, index, bee, isGifted);
            bees.addDiscoveredBee(transformedBee.getBeeType().getName(), isGifted);
        }

        event.setAmount(-amount);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.FEED_TREAT_TO_BEE,
                jelly.getName(), amount).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                bees.getDiscoveredBees() - discoveredBees).callEvent();
    }

}
