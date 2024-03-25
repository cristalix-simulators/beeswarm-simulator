package org.matswuuu.mob.enemymob;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Random;

@RepeatingTask(period = 20)
public class MobSpawner extends BukkitRunnable {
    @Override
    public void run() {
        val current = System.currentTimeMillis();
        val players = Bukkit.getOnlinePlayers();
        for (val player : players) {
            val pLoc = player.getLocation();

            User user = player.getBungeePlayer();
            val entries = user.getMobs().entrySet();
            for (val e : entries) {
                val uuid = e.getKey();
                val mob = e.getValue();

                val spawnArea = mob.getSpawnArea();
                val isOnArea = spawnArea.stream()
                        .anyMatch(l -> (l.getWorld() == pLoc.getWorld()) &&
                                (l.getBlockX() == pLoc.getBlockX()) &&
                                (l.getBlockY() == pLoc.getBlockY() - 1) &&
                                (l.getBlockZ() == pLoc.getBlockZ()));

                    if (!mob.isAlive() && isOnArea && (mob.getTimeCreated() < current - mob.getRespawnCooldown() * 1_000L)) {
                    val random = new Random();
                    val x = pLoc.getBlockX() + random.nextInt(8) - 4;
                    val z = pLoc.getBlockZ() + random.nextInt(8) - 4;

                    new PlayerEnemyMobSpawnEvent(player, mob, uuid, x, pLoc.getBlockY(), z).callEvent();
                    mob.setAlive(true);
                    mob.setTimeCreated(System.currentTimeMillis());
                }
            }
        }
    }
}