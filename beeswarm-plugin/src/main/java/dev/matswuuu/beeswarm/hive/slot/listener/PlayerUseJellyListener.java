
package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.item.base.jelly.Jelly;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseJellyListener {

    EggManager eggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Jelly> event) {
        var user = event.getGamePlayer();
        var index = event.getIndex();

        var jelly = event.getItem();
        var amount = Math.abs(event.getAmount());
        var data = event.getData();
        var rarityRequired = Bee.Rarity.VALUES[data.readInt() + 1];
        var giftedRequired = data.readBoolean();

        var bee = user.getBees().get(index);
        var uniqueBees = UserUtil.countUniqueBees(user);

        jellyRoll: {
            for (int i = 1; i <= amount; i++) {
                var rolledRarity = jelly.getRarityProbabilityMap().get();
                var isGifted = RandomUtils.nextDouble(0, 1) < jelly.getGiftedChance();

                if (rolledRarity.ordinal() >= rarityRequired.ordinal() && (!giftedRequired || isGifted)) {
                    amount = i;
                    eggManager.transform(rolledRarity, user, index, bee, isGifted);
                    break jellyRoll;
                }
            }

            var rolledRarity = jelly.getRarityProbabilityMap().get();
            eggManager.transform(rolledRarity, user, index, bee, false);
        }

        event.setAmount(-amount);

        new UserCompleteTaskEvent(user, QuestRequirement.FEED_TREAT_TO_BEE,
                jelly.getName(), amount).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE,
                UserUtil.countUniqueBees(user) - uniqueBees).callEvent();
    }

}
