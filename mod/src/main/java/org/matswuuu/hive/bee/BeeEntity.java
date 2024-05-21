package org.matswuuu.hive.bee;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.EntityUtil;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@ToString
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class BeeEntity extends AbstractEntity {

    final int index;

    int damage;
    V3 gatheringBlock;
    boolean movingToPlayer;
    int rotations = 0;
    long lastAttack = 0;

    public BeeEntity(UUID uuid, ItemStack texture, int index, int damage) {
        super(uuid,null,0.02, texture, 2, 2);
        this.index = index;
        this.damage = damage;

        onWorldChange((e, previousWorldName, currentWorldName) -> {
            gatheringBlock = null;
            createEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.scale(0.8, 0.8, 0.8);
        entity.teleport(V3.playerPos.getX(), V3.playerPos.getY(), V3.playerPos.getZ());
    }

    public void followPlayer(V3 beeV3) {
        val player = Enginex.getPlayer();
        val targetV3 = EntityUtil.getEntityV3(player).add(beeV3);

        moveTo(targetV3);
    }

    public boolean moveTo(V3 targetV3) {
        val yaw = getYaw(targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val loc = getEntityV3();
        val currentSpeed = speed + 0.007 * loc.squaredDistance(targetV3) / 100;

        if (loc.squaredDistance(targetV3) < 0.01) return true;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());

        return false;
    }

    public void moveTo(V3 targetV3, AxisAlignedBB bb) {
        val yaw = getYaw(targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val beeBb = entity.getEntityBoundingBox();
        if (bb.intersects(beeBb)) return;

        val loc = getEntityV3();
        val currentSpeed = speed + 0.005 * loc.squaredDistance(targetV3) / 100;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-currentSpeed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

}
