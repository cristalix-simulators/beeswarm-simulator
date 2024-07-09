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
import org.matswuuu.mob.enemymob.areamob.AreaMob;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.mongo.UserDataService;

import java.util.Random;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MobManager extends BukkitRunnable implements InitializableManager {

    UserDataService userDataService;

    @Override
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

        for (var user : userDataService.getOnlineUsers()) {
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
