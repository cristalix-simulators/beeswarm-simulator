package dev.matswuuu.beeswarm.listener.hive.slot;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.base.egg.Egg;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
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
public class GamePlayerUseEggEventListener {

    EggManager eggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Egg> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bees = gamePlayer.getBees();

        var discoveredBees = bees.getDiscoveredBees();
        var uniqueBees = discoveredBees.size();

        var bee = bees.get(index);
        Bee transformedBee;
        if (bee == null) {
            transformedBee = eggManager.hatch(item, gamePlayer, index);
        } else {
            transformedBee = eggManager.transform(item, gamePlayer, index, bee);
        }
        discoveredBees.put(transformedBee.getBeeType().name(), transformedBee.isGifted());

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                discoveredBees.size() - uniqueBees).callEvent();
    }

}
