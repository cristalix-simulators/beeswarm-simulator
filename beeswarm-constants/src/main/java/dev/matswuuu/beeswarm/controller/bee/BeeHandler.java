package dev.matswuuu.beeswarm.controller.bee;

import dev.matswuuu.beeswarm.data.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.util.V3;

import java.util.UUID;

public interface BeeHandler {

    int getPriority();

    V3 handle(UUID playerId, int beeIndex, EntityBee bee);

}
