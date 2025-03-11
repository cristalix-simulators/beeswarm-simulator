package dev.matswuuu.beeswarm.listener.hive.slot;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEgg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEggManager;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUseCertainEggEventListener {

    CertainEggManager certainEggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<CertainEgg> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bees = gamePlayer.getBees();

        var discoveredBees = bees.getDiscoveredBees();
        var uniqueBees = discoveredBees.size();

        var bee = bees.get(index);
        Bee transformedBee;
        if (bee == null) {
            transformedBee = certainEggManager.hatch(item, gamePlayer, index);
        } else {
            transformedBee = certainEggManager.transform(item, gamePlayer, index, bee);
        }
        discoveredBees.put(transformedBee.getBeeType().name(), transformedBee.isGifted());

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                discoveredBees.size() - uniqueBees).callEvent();
    }

}
