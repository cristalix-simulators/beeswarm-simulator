package org.matswuuu.world.listener;

import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PlayerChangedWorldEventListener implements Listener {

    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();
        var beeSwarmWorld = beeSwarmWorldService.getBeeSwarmWorld(playerWorld);

        new AdvancedModTransfer()
                .writeString(beeSwarmWorld.getName()    )
                .send("bss:change_world", player);

        var user = userDataService.getUser(player);
        beeSwarmWorldService.teleportToSpawn(user, beeSwarmWorld);
    }

}
