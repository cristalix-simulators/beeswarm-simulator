package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.event.user.UserChangedWorldEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.structures.WorldManager;

@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserEventManager implements Manager {

    WorldManager worldManager;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        new UserJoinEvent(user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val previousWorld = worldManager.getWorldData(event.getFrom());
        val currentWorld = worldManager.getWorldData(player.getWorld());

        new UserChangedWorldEvent(user, previousWorld, currentWorld);
    }

}
