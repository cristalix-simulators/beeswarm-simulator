package dev.matswuuu.beeswarm.mob;

import dev.matswuuu.beeswarm.event.user.mob.UserEnemyMobDespawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserEnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.AreaMob;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MobManager extends BukkitRunnable {

    GamePlayerService gamePlayerService;

    public void initialize() {
//        AdvancedModTransfer.registerUserChannel("bss:bb_intersects", (u, data) -> {
//            var uuid = data.readUUID();
//            var state = data.readBoolean();
//
//            new UserIntersectEntityBBEvent(u, uuid, state).callEvent();
//        });
    }

    @Override
    public void run() {
        var random = new Random();
        var current = System.currentTimeMillis();

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var pLoc = player.getLocation();

            for (var mob : user.getMobs().values()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                var alive = mob.isAlive();
                var isOnArea = areaMob.getArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new UserEnemyMobDespawnEvent(user, areaMob).callEvent();
                } else if (!alive && isOnArea &&
                        (areaMob.getTimeCreated() < current - areaMob.getRespawnCooldown())) {
                    var x = pLoc.getBlockX() + random.nextInt(8) - 4;
                    var z = pLoc.getBlockZ() + random.nextInt(8) - 4;

                    new UserEnemyMobSpawnEvent(user, areaMob, x, pLoc.getBlockY(), z).callEvent();
                    areaMob.setAlive(true);

                    var respawnTime = user.getStats().get(Stats.MOB_RESPAWN_TIME) - 1;
                    areaMob.setTimeCreated((long) (current - current * respawnTime));
                }
            }
        }
    }

}
