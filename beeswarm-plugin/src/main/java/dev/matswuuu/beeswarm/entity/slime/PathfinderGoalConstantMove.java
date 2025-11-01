package dev.matswuuu.beeswarm.entity.slime;

import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

import javax.annotation.Nullable;
import java.util.Random;

public class PathfinderGoalConstantMove extends PathfinderGoal {

    private final EntityInsentient entity;
    private final double speed;
    private final int maxDistance;
    private final Vec3D mid;
    private double x;
    private double y;
    private double z;

    public PathfinderGoalConstantMove(EntityGooSlime entity, double speed, int maxDistance, Location mid) {
        this.entity = entity;
        this.speed = speed;
        this.maxDistance = maxDistance;
        this.mid = new Vec3D(mid.getX(), mid.getY(), mid.getZ());
        this.a(1); // goal flag: movement
    }

    @Override
    public boolean a() { // shouldExecute
        Vec3D target = getRandomPosition();
        if (target == null) return false;

        // If position is outside allowed radius -> go back to mid
        if (target.distanceSquared(this.mid) > (maxDistance * maxDistance) &&
            new Vec3D(entity.locX, entity.locY, entity.locZ).distanceSquared(mid) > 25) {
            this.x = mid.x;
            this.y = mid.y;
            this.z = mid.z;
        } else {
            this.x = target.x;
            this.y = target.y;
            this.z = target.z;
        }

        return true;
    }

    @Override
    public boolean b() { // shouldContinueExecuting
        return !this.entity.getNavigation().o();
    }

    @Override
    public void c() { // startExecuting
        if (new Vec3D(entity.locX, entity.locY, entity.locZ).distanceSquared(this.mid) > (maxDistance * maxDistance)) {
            this.x = mid.x;
            this.y = mid.y;
            this.z = mid.z;
        }

        this.entity.getNavigation().a(this.x, this.y, this.z, this.speed);
    }

    private Vec3D getRandomPosition() {
        Random random = this.entity.getRandom();

        // Try up to 10 random offsets
        for (int i = 0; i < 10; ++i) {
            double dx = (random.nextInt(11) - 5);
            double dy = 0;
            double dz = (random.nextInt(11) - 5);

            double x = this.entity.locX + dx;
            double y = this.entity.locY + dy;
            double z = this.entity.locZ + dz;

            if (this.entity.world.isEmpty(new BlockPosition(x, y, z)) || i == 9) {
                return new Vec3D(x, y, z);
            }
        }

        return null;
    }

}