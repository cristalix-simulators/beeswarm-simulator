package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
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
public class PlayerCollectPollenGatheringFlameEventListener
        implements BukkitEventListener<PlayerCollectPollenEvent> {

    private static final double PROBABILITY = 0.02;

    FlameService flameService;

    @Override
    public void onEvent(PlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        if (!gamePlayer.hasPassiveAbility(PassiveAbility.GATHERING_FLAME)) return;

        if (RandomUtils.nextDouble(0, 1) <= PROBABILITY) {
            var flowerBlock = event.getFlowerBlock();
            flameService.spawnFlame(gamePlayer, flowerBlock.getLocation());
        }
    }

}
