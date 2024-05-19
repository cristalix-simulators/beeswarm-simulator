package org.matswuuu.mob.enemymob.areamob;

import lombok.val;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.UserEnemyMobDespawnEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Random;

@RepeatingTask(period = 20)
public class MobSpawner extends BukkitRunnable {

    @Override
    public void run() {
        val random = new Random();
        val current = System.currentTimeMillis();

        for (val player : Bukkit.getOnlinePlayers()) {
            val pLoc = player.getLocation();

            User user = player.getBungeePlayer();
            for (val mob : user.getMobs().values()) {
                if (!(mob instanceof AreaMob areaMob)) continue;

                val alive = mob.isAlive();
                val isOnArea = areaMob.getArea().contains(player.getLocation());

                if (alive && !isOnArea) {
                    new UserEnemyMobDespawnEvent(user, areaMob).callEvent();
                } else if (!alive && isOnArea &&
                        (areaMob.getTimeCreated() < current - areaMob.getRespawnCooldown())) {
                    val x = pLoc.getBlockX() + random.nextInt(8) - 4;
                    val z = pLoc.getBlockZ() + random.nextInt(8) - 4;

                    new UserEnemyMobSpawnEvent(user, areaMob, x, pLoc.getBlockY(), z).callEvent();
                    areaMob.setAlive(true);
                    areaMob.setTimeCreated(System.currentTimeMillis());
                }
            }
        }
    }

}