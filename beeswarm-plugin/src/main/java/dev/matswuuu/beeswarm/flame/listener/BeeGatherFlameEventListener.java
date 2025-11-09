package dev.matswuuu.beeswarm.flame.listener;

import dev.matswuuu.beeswarm.bee.event.BeeGatherEvent;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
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
public class BeeGatherFlameEventListener
        implements BukkitEventListener<BeeGatherEvent> {

    FlameService flameService;

    @Override
    public void onEvent(BeeGatherEvent event) {
        var bee = event.getBee();
        if (!bee.getBeeType().getPassives().contains(PassiveAbility.GATHERING_FLAME)) return;

        if (RandomUtils.nextDouble(0, 1) <= flameService.getGatherSpawnProbability()) {
            var gamePlayer = event.getGamePlayer();
            var location = event.getFlowerBlock().getLocation();
            flameService.spawnFlame(gamePlayer, bee, location);
        }
    }

}
