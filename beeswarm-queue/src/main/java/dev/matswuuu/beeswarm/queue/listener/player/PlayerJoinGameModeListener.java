package dev.matswuuu.beeswarm.queue.listener.player;

import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.BukkitCorePlugin;

@Component
public class PlayerJoinGameModeListener {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.getPlayer().setGameMode(GameMode.SPECTATOR);
    }

}
