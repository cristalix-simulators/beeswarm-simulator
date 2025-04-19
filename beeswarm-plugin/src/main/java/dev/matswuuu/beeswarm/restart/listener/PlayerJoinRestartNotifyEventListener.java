package dev.matswuuu.beeswarm.restart.listener;

import dev.matswuuu.beeswarm.restart.RestartService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinRestartNotifyEventListener {

    RestartService restartService;

    @GenericEventHandler
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        if (restartService.getUntilRestart() > 0) {
            restartService.sendPopUp(Set.of(player));
        }
    }

}
