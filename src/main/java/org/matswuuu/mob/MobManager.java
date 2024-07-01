package org.matswuuu.mob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.UserEnemyMobDespawnEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.mob.enemymob.areamob.AreaMob;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Random;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MobManager extends BukkitRunnable implements InitializableManager {

    UserDataService userDataService;

    @Override
    public void initialize() {
//        AdvancedModTransfer.registerUserChannel("bss:bb_intersects", (u, data) -> {
//            val uuid = data.readUUID();
//            val state = data.readBoolean();
//
//            new UserIntersectEntityBBEvent(u, uuid, state).callEvent();
//        });
    }

    @Override
    public void run() {
        val random = new Random();
        val current = System.currentTimeMillis();

        for (val user : userDataService.getOnlineUsers()) {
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

                    val respawnTime = user.getStats().get(Stats.MOB_RESPAWN_TIME) - 1;
                    areaMob.setTimeCreated((long) (current - current * respawnTime));
                }
            }
        }
    }

}
