package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.BeeEntityController;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Comparator;
import java.util.UUID;

public class ServerBeeEntityController implements BeeEntityController {

    GamePlayerService gamePlayerService;

    @Override
    public V3 getOriginalPosition(UUID playerId) {
        var location = Bukkit.getPlayer(playerId).getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    public void setFlowerBlockTarget() {

    }

    public boolean setMobTarget(User user, EntityBee bee) {
        var targetMobs = user.getTargetMobs();
        if (targetMobs.isEmpty()) return false;

        var playerLocation = user.getPlayer().getLocation();
        targetMobs.sort(Comparator.comparing(mob -> {
            var mobLocation = MCUtil.toLocation(mob.getEntity());
            return mobLocation.getWorld().equals(playerLocation.getWorld()) ?
                    mobLocation.distanceSquared(playerLocation) : Double.MAX_VALUE;
        }));

        var location = targetMobs.getFirst().getLocation();
        bee.setTarget(new V3(location.getX(), location.getY(), location.getZ()));
        return true;
    }

    @Scheduled(fixedRate = 5)
    public void move() {
        for (var gamePlayer : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var playerId = gamePlayer.getId();
            var beeList = gamePlayer.getBees();
            for (var bee : beeList) {
                move(playerId, bee);
            }
        }
    }

}
