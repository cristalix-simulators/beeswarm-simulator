package dev.matswuuu.beeswarm.player.listener;

import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeGamePlayerLoadEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    BeeSwarmGamePlayerService playerService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        playerService.updatePlayerData(gamePlayer, PlayerData.getIDs());
    }

}
