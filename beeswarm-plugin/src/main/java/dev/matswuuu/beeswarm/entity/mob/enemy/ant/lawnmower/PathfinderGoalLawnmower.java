package dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathfinderGoalLawnmower extends PathfinderGoalRandomStroll {

    BlockPosition targetPosition;

    public PathfinderGoalLawnmower(EntityCreature entity, Location targetLocation) {
        super(entity, 1, 0);
        targetPosition = MCUtil.toBlockPosition(targetLocation);
    }

    @Override
    public boolean a() {
        this.b = targetPosition.getX();
        this.c = targetPosition.getY();
        this.d = targetPosition.getZ();
        return true;
    }

}