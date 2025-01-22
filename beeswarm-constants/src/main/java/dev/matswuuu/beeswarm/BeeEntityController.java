package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import lombok.val;
import lombok.var;

import java.util.List;
import java.util.UUID;

public interface BeeEntityController {

    int BOUND = 5;

    V3 getOriginalPosition(UUID playerId);

    default V3 getTarget(int beeIndex, List<V3> targets) {
        val current = TimeUtil.now();
        val index = (int) ((current + beeIndex) % targets.size());
        return targets.get(Math.abs(index));
    }

    default V3 getRandomTarget(UUID playerId) {
        val current = TimeUtil.now();
        val originalPosition = getOriginalPosition(playerId);
        val x = (current % 10) - BOUND;
        val z = ((current / 10) % 10) - BOUND;
        return originalPosition.add(x, 0, z);
    }

    default void move(UUID playerId, EntityBee bee) {
        var target = bee.getTarget();
        if (target == null) {
            target = getRandomTarget(playerId);
            bee.setTarget(target);
        }

        val speed = bee.getSpeed();
        val currentPosition = bee.getPosition();

        val currentSpeed = speed + 0.09 * currentPosition.squaredDistance(target) / 100;
        val position = currentPosition.clone()
                .subtract(target)
                .normalize()
                .multiply(-currentSpeed)
                .add(currentPosition);
        bee.setPosition(position);
    }

}
