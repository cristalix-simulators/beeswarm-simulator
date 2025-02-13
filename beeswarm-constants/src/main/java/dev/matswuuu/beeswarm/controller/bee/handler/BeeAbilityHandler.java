package dev.matswuuu.beeswarm.controller.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.BeeHandler;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class BeeAbilityHandler implements BeeHandler {

    BeeEntityController beeEntityController;

    protected BeeAbilityHandler(BeeEntityController beeEntityController) {
        this.beeEntityController = beeEntityController;
        beeEntityController.registerHandler(this);
    }

    abstract protected V3 getToken(UUID playerId, int beeIndex);

    abstract protected void spawnToken(UUID playerId, int beeIndex);

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE - 2;
    }

    @Override
    public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
        val token = getToken(playerId, beeIndex);
        if (token == null) return null;

        if (token.squaredDistance(bee.getPosition()) < 0.01) {
            spawnToken(playerId, beeIndex);
        }

        return token;
    }

}
