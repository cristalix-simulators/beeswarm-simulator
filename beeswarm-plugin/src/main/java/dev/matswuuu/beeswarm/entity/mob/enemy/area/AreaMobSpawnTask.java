package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.stat.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AreaMobSpawnTask extends BukkitRunnable {

    GamePlayerService gamePlayerService;
    Map<String, Location> enemyMobsSpawnPoints;

    @Override
    public void run() {
        var current = System.currentTimeMillis();

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();

            for (var mob : user.getMobs()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                var alive = mob.isAlive();
                var isOnArea = areaMob.getSpawnArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new EnemyMobDieEvent<>(user, areaMob).callEvent();
                } else if (!alive && isOnArea &&
                        mob.getTimeCreated() < System.currentTimeMillis() - GamePlayerUtil.getRespawnTime(user, mob)) {
                    areaMob.setAlive(true);
                    areaMob.setTimeCreated(current);

                    var spawnLocation = enemyMobsSpawnPoints.get(areaMob.getOriginalName());
                    new EnemyMobSpawnEvent<>(user, areaMob, spawnLocation).callEvent();
                }
            }
        }
    }

}
