package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PathfinderGoal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathfinderGoalEventMob extends PathfinderGoal {

    EntityEventMob mob;
    BoundingBox area;

    public PathfinderGoalEventMob(EntityEventMob mob) {
        this.mob = mob;
        this.area = mob.getArea();
    }

    @Override
    public boolean a() {
        return false;
    }

}
