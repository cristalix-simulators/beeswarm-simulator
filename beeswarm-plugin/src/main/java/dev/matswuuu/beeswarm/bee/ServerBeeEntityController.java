package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.ChunkProviderServer;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ServerBeeEntityController extends BeeEntityController {

    GamePlayerService gamePlayerService;

    @NonFinal
    long lastSync;

    @Override
    public V3 getPlayerPosition(UUID playerId) {
        var location = Bukkit.getPlayer(playerId).getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public int getBlockId(UUID playerId, int x, int y, int z) {
        var world = Bukkit.getPlayer(playerId).getWorld();
        var worldServer = WorldUtil.getNMSWorld(world);
        var chunkProvider = (ChunkProviderServer) worldServer.getChunkProvider();

        if (chunkProvider.isLoaded(x >> 4, z >> 4)) {
            return world.getBlockAt(x, y, z).getType().getId();
        } else {
            return -1;
        }
    }

    @Scheduled(fixedRate = 10)
    public void move() {
        var current = TimeUtil.millis();
        if (lastSync < current - TimeUnit.SECONDS.toMillis(5)) {
            lastSync = current;
            ModTransferManager.get().sendAll(MessageChannel.ENTITY_SYNCHRONIZE_TIME, current);
        }

        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            var playerId = gamePlayer.getId();
            var beeList = gamePlayer.getBees();
            if (beeList == null) continue; // Somehow that's possible

            for (int i = 0; i < beeList.size(); i++) {
                var bee = beeList.get(i);
                if (bee == null) continue;

                if (bee.getPosition() == null) {
                    bee.setPosition(getPlayerPosition(playerId));
                }

                try {
                    move(playerId, i, bee, 0.5F);
                } catch (Exception e) {
                    log.error("Error while moving bee", e);
                }
            }
        }
    }

}
