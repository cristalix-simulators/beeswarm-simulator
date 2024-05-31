package org.matswuuu.mob.enemymob.areamob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.UserEnemyMobDespawnEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Random;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MobSpawnerManager extends BukkitRunnable implements Manager {

    UserRepository userRepository;

    @Override
    public void run() {
        val random = new Random();
        val current = System.currentTimeMillis();

        for (val user : userRepository.getOnlineUsers()) {
            val player = user.getPlayer();
            val pLoc = player.getLocation();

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