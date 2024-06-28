package org.matswuuu.world.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.world.BeeSwarmWorld;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PlayerChangedWorldEventListener implements Listener {

    UserService userService;
    BeeSwarmWorldService beeSwarmWorldService;

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();
        var beeSwarmWorld = beeSwarmWorldService.getGameWorld(playerWorld);

        new AdvancedModTransfer()
                .writeString(beeSwarmWorld.getName())
                .send("bss:change_world", player);

        var user = userService.getUser(player);
        beeSwarmWorldService.teleportToSpawn(user, beeSwarmWorld);
    }

}
