package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.controller.bee.BeeHandler;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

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
    public int getBlockId(UUID playerId, double x, double y, double z) {
        val world = Bukkit.getPlayer(playerId).getWorld();
        val block = new Location(world, x, y, z).getBlock();
        return block.getType().getId();
    }

    @Scheduled(fixedRate = 10)
    public void move() {
        val current = TimeUtil.now();
        if (lastSync < current - TimeUnit.SECONDS.toMillis(30)) {
            lastSync = current;
            ModTransferManager.get().sendAll(ModTransferChannel.ENTITY_SYNCHRONIZE_TIME, current);
        }

        for (var gamePlayer : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var playerId = gamePlayer.getId();
            var beeList = gamePlayer.getBees();

            for (int i = 0; i < beeList.size(); i++) {
                var bee = beeList.get(i);
                if (bee == null) continue;

                if (bee.getPosition() == null) {
                    bee.setPosition(getPlayerPosition(playerId));
                }

                move(playerId, i, bee);
            }
        }
    }

}
