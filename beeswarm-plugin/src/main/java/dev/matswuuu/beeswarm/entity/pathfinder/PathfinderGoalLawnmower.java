package dev.matswuuu.beeswarm.entity.pathfinder;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.BlockPosition;
import net.minecraft.server.v1_12_R1.EntityCreature;
import net.minecraft.server.v1_12_R1.MCUtil;
import net.minecraft.server.v1_12_R1.PathfinderGoalRandomStroll;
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