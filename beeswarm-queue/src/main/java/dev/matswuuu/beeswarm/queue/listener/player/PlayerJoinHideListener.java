package dev.matswuuu.beeswarm.queue.listener.player;

import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.library.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinHideListener {

    AbstractSpringPlugin plugin;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        for (var other : Bukkit.getOnlinePlayers()) {
            player.hidePlayer(plugin, other);
            other.hidePlayer(plugin, player);
        }
    }

}
