package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeAmuletEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    AmuletService amuletService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        amuletService.normalizeAmulets(gamePlayer);

        for (var amulet : gamePlayer.getAmulets().values()) {
            new StativeEquippedEvent<>(gamePlayer, amulet).callEvent();
        }
    }

}
