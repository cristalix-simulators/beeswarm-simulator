package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobSpawnTask extends BukkitRunnable {

    GamePlayerService gamePlayerService;

    @Override
    public void run() {
        var random = new Random();
        var current = System.currentTimeMillis();

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var playerLocation = player.getLocation();

            for (var mob : user.getMobs()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                var alive = mob.isAlive();
                var isOnArea = areaMob.getSpawnArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new EnemyMobDieEvent<>(user, areaMob).callEvent();
                } else if (!alive && isOnArea &&
                        (areaMob.getTimeCreated() < current - areaMob.getRespawnCooldown())) {
                    var x = playerLocation.getBlockX() + random.nextInt(8) - 4;
                    var z = playerLocation.getBlockZ() + random.nextInt(8) - 4;

                    new EnemyMobSpawnEvent<>(user, areaMob, x, playerLocation.getBlockY(), z).callEvent();
                    areaMob.setAlive(true);

                    var respawnTime = user.getStats().get(Stats.MOB_RESPAWN_TIME) - 1;
                    areaMob.setTimeCreated((long) (current - current * respawnTime));
                }
            }
        }
    }

}
