package dev.matswuuu.beeswarm.mod.entity.mob.publicmob.firefly;

import dev.matswuuu.beeswarm.mod.entity.Moving;
import dev.matswuuu.beeswarm.mod.entity.mob.publicmob.PublicMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Firefly extends PublicMob<Firefly> implements Moving {
    @Override
    public double getSpeed() {
        return 0;
    }

    @Override
    public void tick() {

    }
//
//    boolean intersected;
//    boolean day;
//
//    public Firefly(UUID uuid, String world, ItemStack texture) {
//        super(uuid, world, 0.02, texture, 2, 2);
//        this.location = new Location(world, 0, 150, 0);
//    }
//
//    @Override
//    public void move() {
//        if (!alive) return;
//
//        val target = targets.get(0);
//
//        if (location.squaredDistance(target) < 0.01) {
//            if (targets.size() > 1)
//                targets.remove(0);
//
//            if (day) new EntityDieEvent(this).call();
//
//            renderEntity.setYaw(renderEntity.getPrevRotationYaw() + 5);
//            return;
//        }
//
//        val yaw = getTargetYaw(target);
//        renderEntity.setYaw(yaw);
//        renderEntity.setRotationYawHead(yaw);
//
//        val vector = location.clone().subtract(target).normalize().multiply(-speed).add(location);
//        val x = vector.getX();
//        val y = vector.getY();
//        val z = vector.getZ();
//
//        renderEntity.teleport(x, y, z);
//        lastLoc = new V3(x, y, z);
//    }

}
