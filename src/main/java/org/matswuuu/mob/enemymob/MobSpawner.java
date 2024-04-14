package org.matswuuu.mob.enemymob;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Random;

@RepeatingTask(period = 20)
public class MobSpawner extends BukkitRunnable {
    @Override
    public void run() {
        val current = System.currentTimeMillis();
        for (val player : Bukkit.getOnlinePlayers()) {
            val pLoc = player.getLocation();

            User user = player.getBungeePlayer();
            for (val mob : user.getMobs().values()) {
                if (!(mob instanceof FieldMob fieldMob)) continue;

                val spawnArea = fieldMob.getSpawnArea();
                val isOnArea = spawnArea.stream()
                        .anyMatch(l -> (l.getWorld() == pLoc.getWorld()) &&
                                (l.getBlockX() == pLoc.getBlockX()) &&
                                (l.getBlockY() == pLoc.getBlockY() - 1) &&
                                (l.getBlockZ() == pLoc.getBlockZ()));

                if (!fieldMob.isAlive() && isOnArea &&
                        (fieldMob.getTimeCreated() < current - fieldMob.getRespawnCooldown() * 1_000L)) {
                    val random = new Random();
                    val x = pLoc.getBlockX() + random.nextInt(8) - 4;
                    val z = pLoc.getBlockZ() + random.nextInt(8) - 4;

                    new PlayerEnemyMobSpawnEvent(player, fieldMob, x, pLoc.getBlockY(), z).callEvent();
                    fieldMob.setAlive(true);
                    fieldMob.setTimeCreated(System.currentTimeMillis());
                }
            }
        }
    }
}