package dev.matswuuu.beeswarm.mod.data.entity.bee;

import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Bee extends AbstractArmorStandEntity<Bee> implements EntityBee {

    final int index;

    V3 gatheringBlock;
    @Builder.Default
    V3 position = new V3();
    boolean movingToPlayer;
    int rotations;

    boolean hidden;

    private float getTargetYaw(V3 loc) {
        val dx = location.getX() - loc.getX();
        val dz = location.getZ() - loc.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180D);
    }

    @Override
    public void create() {
        super.create();
        setScale(0.85);
        setLocation(EntityUtil.getPlayerLocation());

        if (hidden) setTexture(AbstractEntity.NULL);
    }

    public void followPlayer() {
        moveTo(EntityUtil.getPlayerV3().add(position));
    }

    public boolean moveTo(V3 targetV3) {
        if (location.squaredDistance(targetV3) < 0.01) return true;

        val yaw = getTargetYaw(targetV3);
        val currentSpeed = getSpeed() + 0.007 * location.squaredDistance(targetV3) / 100;
        val loc = location.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(location);
        setLocation(loc.setYaw(yaw));

        return false;
    }

    public void moveTo(V3 targetV3, AxisAlignedBB bb) {
        if (bb.intersects(entity.getEntityBoundingBox())) return;

        val yaw = getTargetYaw(targetV3);
        val currentSpeed = getSpeed() + 0.015 * location.squaredDistance(targetV3) / 100;
        val loc = location.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(location);
        setLocation(loc.setYaw(yaw));
    }

    public void hide() {
        setTexture(AbstractEntity.NULL);
        hidden = true;
    }

    public void show() {
        setTexture(texture);
        hidden = false;
    }

}
