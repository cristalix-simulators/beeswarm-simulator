package dev.matswuuu.beeswarm.controller.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.BeeHandler;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.V3;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class BeeHiveHandler implements BeeHandler {

    Map<UUID, Map<Integer, ConvertingBeeData>> convertingBeeMap = new ConcurrentHashMap<>();
    BeeEntityController beeEntityController;

    protected BeeHiveHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    abstract public V3 getHiveSlotPosition(int beeIndex);

    abstract public void makeHoney(UUID playerId, int beeIndex);

    public void setConverting(UUID playerId, boolean converting) {
        if (converting) convertingBeeMap.put(playerId, new HashMap<>());
        else convertingBeeMap.remove(playerId);
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE - 2;
    }

    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        val map = convertingBeeMap.get(playerId);
        if (map == null) {
            bee.setSpeed(EntityBee.DEFAULT_SPEED);
            return null;
        }
        val data = map.computeIfAbsent(beeIndex, k -> new ConvertingBeeData());
        bee.setSpeed(EntityBee.DEFAULT_SPEED + 0.02F);

        if (data.isMovingTowardsPlayer()) {
            if (beeEntityController.isTargetReached(bee)) {
                data.setMovingTowardsPlayer(false);
            }

            return beeEntityController.getPlayerPosition(playerId);
        } else {
            if (beeEntityController.isTargetReached(bee)) {
                val yaw = data.getYaw() + 7;
                if (yaw >= 360 * 2) {
                    data.setYaw(0);
                    makeHoney(playerId, beeIndex);
                    data.setMovingTowardsPlayer(true);
                    return beeEntityController.getPlayerPosition(playerId);
                } else {
                    data.setYaw(yaw);
                    bee.setYaw(yaw);
                }
            }

            return getHiveSlotPosition(beeIndex);
        }
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    private static class ConvertingBeeData {

        boolean movingTowardsPlayer = true;
        float yaw;

    }

}
