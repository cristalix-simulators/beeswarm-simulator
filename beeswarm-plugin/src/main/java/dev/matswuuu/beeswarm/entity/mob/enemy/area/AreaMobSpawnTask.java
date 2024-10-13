package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobSpawnTask extends BukkitRunnable {

    GamePlayerService gamePlayerService;
    Map<String, Location> enemyMobsSpawnPoints;

    @Override
    public void run() {
        var current = System.currentTimeMillis();

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var respawnTime = user.getStats().get(Stats.MOB_RESPAWN_TIME);

            for (var mob : user.getMobs()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                var alive = mob.isAlive();
                var isOnArea = areaMob.getSpawnArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new EnemyMobDieEvent<>(user, areaMob).callEvent();
                } else if (!alive && isOnArea && timePassed(mob, respawnTime)) {
                    areaMob.setAlive(true);
                    areaMob.setTimeCreated(current);

                    var spawnLocation = enemyMobsSpawnPoints.get(areaMob.getOriginalName());
                    new EnemyMobSpawnEvent<>(user, areaMob, spawnLocation).callEvent();
                }
            }
        }
    }

    private boolean timePassed(EnemyMob mob, double respawnTime) {
        var respawnCooldown = mob.getRespawnCooldown();
        return mob.getTimeCreated() < System.currentTimeMillis() -
                respawnCooldown - respawnCooldown * respawnTime;
    }

}
