package dev.matswuuu.beeswarm.bubble.listener;

import dev.matswuuu.beeswarm.bee.event.BeeGatherEvent;
import dev.matswuuu.beeswarm.bubble.BubbleService;
import dev.matswuuu.beeswarm.data.bee.BeePassive;
import dev.matswuuu.beeswarm.flame.FlameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGatherBubbleEventListener
        implements BukkitEventListener<BeeGatherEvent> {

    BubbleService bubbleService;

    @Override
    public void onEvent(BeeGatherEvent event) {
        var bee = event.getBee();
        if (!bee.getBeeType().getPassives().contains(BeePassive.GATHERING_BUBBLE)) return;

        if (RandomUtils.nextDouble(0, 1) <= bubbleService.getGatherSpawnProbability()) {
            var gamePlayer = event.getGamePlayer();
            var location = event.getFlowerBlock().getLocation();
            bubbleService.spawnBubble(gamePlayer, bee, location);
        }
    }

}
