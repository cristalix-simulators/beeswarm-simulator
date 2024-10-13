package dev.matswuuu.beeswarm.entity.mob.enemy.ant;

import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import net.minecraft.server.v1_12_R1.Entity;

public interface CollidableAnt {

    Entity getEntity();

    default boolean intersectPlayer(AxisAlignedBB playerBoundingBox) {
        var entity = getEntity();
        return entity != null && entity.boundingBox.intersects(playerBoundingBox);
    }

}
