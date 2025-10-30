package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEggManager;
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
public class GamePlayerUseCertainEggEventListener {

    CertainEggManager certainEggManager;
    GuideService guideService;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<CertainEgg> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bees = gamePlayer.getBees();
        var discoveredBees = bees.getDiscoveredBees();

        var bee = bees.get(index);
        Bee transformedBee;
        if (bee == null) {
            transformedBee = certainEggManager.hatch(item, gamePlayer, index);
        } else {
            transformedBee = certainEggManager.transform(item, gamePlayer, index, bee);
        }
        bees.addDiscoveredBee(transformedBee.getBeeType().getName(), transformedBee.isGifted());

        guideService.completeRequirement(gamePlayer, "get-first-bee", 1);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DISCOVER_BEE_TYPE,
                bees.getDiscoveredBees() - discoveredBees).callEvent();
    }

}
