package dev.matswuuu.beeswarm.entity.mob.publicmob.firefly;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.entity.mob.publicmob.PublicMob;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.mob.publicmob.PublicMob;
import ru.cristalix.enginex.util.V3;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Firefly extends PublicMob<Firefly> implements Moving {

    boolean intersected;
    boolean day;

    public Firefly(UUID uuid, String world, ItemStack texture) {
        super(uuid, world, 0.02, texture, 2, 2);
        this.location = new Location(world, 0, 150, 0);
    }

    @Override
    public void move() {
        if (!alive) return;

        val target = targets.get(0);

        if (location.squaredDistance(target) < 0.01) {
            if (targets.size() > 1)
                targets.remove(0);

            if (day) new EntityDieEvent(this).call();

            entity.setYaw(entity.getPrevRotationYaw() + 5);
            return;
        }

        val yaw = getYaw(target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val vector = location.clone().subtract(target).normalize().multiply(-speed).add(location);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);
        lastLoc = new V3(x, y, z);
    }

}
