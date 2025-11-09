package dev.matswuuu.beeswarm.bee.ability.listener.soul;

import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.passive.soul.FlowerSoulService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCollectPollenSoulEventListener
        implements BukkitEventListener<PlayerCollectPollenEvent> {

    FlowerSoulService soulService;

    @Override
    public void onEvent(PlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        var flowerBlock = event.getFlowerBlock();
        soulService.addSoul(gamePlayer, flowerBlock);
    }

}
