package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.EnemyMobService;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AreaMobSpawnTask {

    GamePlayerService gamePlayerService;
    EnemyMobService enemyMobService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void run() {
        for (var user : gamePlayerService.<User>getOnlineGamePlayers()) {
            var player = user.getPlayer();

            for (var mob : user.getMobs()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                var alive = mob.isAlive();
                var isOnArea = areaMob.getSpawnArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new EnemyMobDieEvent<>(user, areaMob).callEvent();
                } else if (!alive && isOnArea &&
                        mob.getDeathTime() < System.currentTimeMillis() - GamePlayerUtil.getRespawnCooldown(user, mob)) {
                    areaMob.setAlive(true);

                    var spawnLocation = enemyMobService.getSpawnLocation(mob);
                    new EnemyMobSpawnEvent<>(user, areaMob, spawnLocation).callEvent();
                }
            }
        }
    }

}
