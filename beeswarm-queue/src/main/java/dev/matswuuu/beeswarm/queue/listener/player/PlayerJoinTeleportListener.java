package dev.matswuuu.beeswarm.queue.listener.player;

import com.destroystokyo.paper.Title;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

import dev.matswuuu.beeswarm.queue.util.Constants;

@Component
public class PlayerJoinTeleportListener {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var world = Bukkit.getWorld(Constants.DEFAULT_WORLD_NAME);
        event.getPlayer().teleport(world.getSpawnLocation());
    }

}
