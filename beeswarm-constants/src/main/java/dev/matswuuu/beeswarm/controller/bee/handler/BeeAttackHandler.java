package dev.matswuuu.beeswarm.controller.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.BeeHandler;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class BeeAttackHandler implements BeeHandler {

    BeeEntityController beeEntityController;

    protected BeeAttackHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    abstract protected SortedMap<V3, Integer> getTargetMobs(UUID playerId);

    abstract protected V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex);

    abstract protected void attack(UUID playerId, int beeIndex);

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE - 1;
    }

    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        val targetMobs = getTargetMobs(playerId);

        if (targetMobs.isEmpty()) {
            bee.setSpeed(EntityBee.DEFAULT_SPEED);
            return null;
        } else {
            bee.setSpeed(EntityBee.DEFAULT_SPEED + 0.1F);

            val targetIndex = targetMobs.firstEntry().getValue();
            val beePosition = getBeePosition(playerId, beeIndex, targetIndex);

            if (bee.getPosition().squaredDistance(beePosition) <= 1.5) {
                attack(playerId, beeIndex);
            }

            return beePosition;
        }
    }

}
