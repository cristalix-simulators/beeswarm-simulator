package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
public class PlayerChangedWorldEventListener {

    BeeSwarmWorldService beeSwarmWorldService;

    @GenericEventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();
        var beeSwarmWorld = beeSwarmWorldService.getBeeSwarmWorld(playerWorld);

        ModTransferManager.get().send(ModTransferChannel.CHANGE_WORLD, player, beeSwarmWorld.getName());
        beeSwarmWorldService.teleportToSpawn(UserUtil.getUser(player), beeSwarmWorld);
    }

}
