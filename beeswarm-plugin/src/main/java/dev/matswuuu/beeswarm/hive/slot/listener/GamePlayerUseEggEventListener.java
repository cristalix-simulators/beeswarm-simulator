package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.item.egg.Egg;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUseEggEventListener {

    EggManager eggManager;
    GuideService guideService;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Egg> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bees = gamePlayer.getBees();
        var discoveredBees = bees.getDiscoveredBees();

        var bee = bees.get(index);
        Bee transformedBee;
        if (bee == null) {
            transformedBee = eggManager.hatch(item, gamePlayer, index);
        } else {
            transformedBee = eggManager.transform(item, gamePlayer, index, bee);
        }
        bees.addDiscoveredBee(transformedBee.getBeeType().getName(), transformedBee.isGifted());

        guideService.completeRequirement(gamePlayer, "get-first-bee", 1);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                bees.getDiscoveredBees() - discoveredBees).callEvent();
    }

}
