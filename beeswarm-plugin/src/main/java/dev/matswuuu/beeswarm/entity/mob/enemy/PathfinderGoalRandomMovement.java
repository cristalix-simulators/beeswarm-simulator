package dev.matswuuu.beeswarm.entity.mob.enemy;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathfinderGoalRandomMovement extends PathfinderGoalRandomStroll {

    int maxDistance;
    Vec3D mid;

    public PathfinderGoalRandomMovement(EntityCreature entity, double speed,
                                        int maxDistance, Location mid) {
        super(entity, speed, 0);
        this.maxDistance = maxDistance;
        this.mid = new Vec3D(mid.getX(), mid.getY(), mid.getZ());
    }

    @Override
    public boolean a() {
        var v3 = RandomPositionGenerator.b(this.a, 10, 7);
        if (v3 == null) {
            return false;
        } else {
            if (mid.distanceSquared(v3) > maxDistance) {
                this.b = mid.x;
                this.c = mid.y;
                this.d = mid.z;
            } else {
                this.b = v3.x;
                this.c = v3.y;
                this.d = v3.z;
            }
            return true;
        }
    }

}
