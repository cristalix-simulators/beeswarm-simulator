package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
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
