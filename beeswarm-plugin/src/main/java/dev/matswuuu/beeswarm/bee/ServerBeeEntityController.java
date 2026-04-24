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
import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ServerBeeEntityController extends BeeEntityController {

    private static final long MOVE_RATE = 25L;

    GamePlayerService gamePlayerService;
    ThreadLocal<PlayerContext> currentPlayerContext = new ThreadLocal<>();

    @NonFinal
    long lastSync;

    @Override
    public V3 getPlayerPosition(UUID playerId) {
        var context = currentPlayerContext.get();
        var player = context != null && context.playerId().equals(playerId) ?
                context.player() : Bukkit.getPlayer(playerId);
        var location = player.getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public int getBlockId(UUID playerId, int x, int y, int z) {
        var context = currentPlayerContext.get();
        var world = context != null && context.playerId().equals(playerId) ?
                context.world() : Bukkit.getPlayer(playerId).getWorld();
        var chunkProvider = context != null && context.playerId().equals(playerId) ?
                context.chunkProvider() : (ChunkProviderServer) WorldUtil.getNMSWorld(world).getChunkProvider();

        if (chunkProvider.isLoaded(x >> 4, z >> 4)) {
            return world.getBlockAt(x, y, z).getType().getId();
        } else {
            return -1;
        }
    }

    @Scheduled(fixedRate = MOVE_RATE)
    public void move() {
        var current = TimeUtil.millis();
        if (lastSync < current - TimeUnit.SECONDS.toMillis(5)) {
            lastSync = current;
            ModTransferManager.get().sendAll(MessageChannel.ENTITY_SYNCHRONIZE_TIME, current);
        }

        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            var playerId = gamePlayer.getId();
            var player = gamePlayer.getPlayer();
            if (player == null) continue;

            var beeList = gamePlayer.getBees();
            if (beeList == null || beeList.isEmpty()) continue; // Somehow that's possible

            var context = new PlayerContext(
                    playerId,
                    player,
                    player.getWorld(),
                    (ChunkProviderServer) WorldUtil.getNMSWorld(player.getWorld()).getChunkProvider()
            );
            currentPlayerContext.set(context);
            try {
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
            } finally {
                currentPlayerContext.remove();
            }
        }
    }

    private record PlayerContext(UUID playerId,
                                 Player player,
                                 World world,
                                 ChunkProviderServer chunkProvider) {
    }

}
