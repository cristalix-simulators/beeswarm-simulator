package org.matswuuu.hive.bee;

import dev.xdark.clientapi.ClientApi;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.token.BeeToken;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeManager {
    final ClientApi clientApi = Enginex.getClientApi();
    final EntityPlayerSP player = Enginex.getPlayer();


    final List<Integer> POLLEN_ID = Arrays.asList(2, 35);
    final List<BeeEntity> bees = new LinkedList<>();

    boolean isAfk;
    double lastX;
    double lastZ;

    public BeeManager() {
        Enginex.registerEvent(GameLoop.class, event -> {
            //if ()

            for (val b : bees) {
            }
        });

        val syncExecutorService = clientApi.syncExecutorService();

        syncExecutorService.scheduleAtFixedRate(this::isAfk, 0, 3, TimeUnit.SECONDS);
    }

    private void isAfk() {
        val x = player.getX();
        val z = player.getZ();

        isAfk = (lastX == x) && (lastZ == z);
        lastX = x;
        lastZ = z;
    }

//    public boolean followPlayer() {
//        loc = getEntityV3(entity);
//        val targetV3 = getEntityV3(targetEntity);
//
//        val vector = loc.clone().subtract(targetV3).normalize().multiply(speed);
//        vector.add(loc);
//
//        val yaw = getYaw(loc, targetV3);
//        entity.setYaw(yaw);
//        entity.setRotationYawHead(yaw);
//
//        val intersects = entity.getEntityBoundingBox().intersects(targetEntity.getEntityBoundingBox());
//        if (intersects) return true;
//
//        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
//
//        return false;
//    }
}
