package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class Bee extends AbstractArmorStandEntity<Bee> {

    final int index;

    V3 gatheringBlock;
    boolean movingToPlayer;
    int rotations;

    public Bee(int index, ItemStack texture) {
        this.index = index;
        this.speed = 0.02;
        this.width = 2;
        this.height = 2;
        this.texture = texture;
    }

    public void create() {
        super.create();
        entity.scale(0.8, 0.8, 0.8);
        setLocation(new Location(EntityUtil.getPlayerV3()));
    }

    public void followPlayer(V3 beeV3) {
        moveTo(EntityUtil.getPlayerV3().add(beeV3));
    }

    public boolean moveTo(V3 targetV3) {
        if (location.squaredDistance(targetV3) < 0.01) return true;

        val yaw = getYaw(targetV3);
        val currentSpeed = speed + 0.007 * location.squaredDistance(targetV3) / 100;
        val loc = location.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(location);
        setLocation(loc.setYaw(yaw));

        return false;
    }

    public void moveTo(V3 targetV3, AxisAlignedBB bb) {
        if (bb.intersects(entity.getEntityBoundingBox())) return;

        val yaw = getYaw(targetV3);
        val currentSpeed = speed + 0.01 * location.squaredDistance(targetV3) / 100;
        val loc = location.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(location);
        setLocation(loc.setYaw(yaw));
    }

}
