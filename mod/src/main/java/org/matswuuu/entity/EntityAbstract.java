package org.matswuuu.entity;

import dev.xdark.clientapi.block.state.BlockState;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.world.World;
import lombok.*;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.MathUtil;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public abstract class EntityAbstract {
    protected static final HashSet<EntityAbstract> entities = new HashSet<>();

    protected final EntityArmorStand entity = (EntityArmorStand) Enginex.getClientApi().entityProvider()
            .newEntity(EntityProvider.ARMOR_STAND, Enginex.getWorld());

    @Setter
    protected V3 loc = getEntityV3(entity);

    protected EntityAbstract() {
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setSize(2f, 2f);

        entity.teleport(0, 100, 0);

        entity.setItemInSlot(EntityEquipmentSlot.HEAD, ItemStack.of(Item.of(397), 1, 1));

        Enginex.getWorld().spawnEntity(entity);
    }

    public boolean moveTo(Entity targetEntity) {
        loc = getEntityV3(entity);
        V3 targetV3 = getEntityV3(targetEntity);

        V3 vector = loc.clone().subtract(targetV3).normalize().multiply(-0.01);
        vector.add(loc);

        float yaw = getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        boolean intersects = entity.getEntityBoundingBox().intersects(targetEntity.getEntityBoundingBox());
        if (intersects) return true;

        entity.teleport(vector.getX(), vector.getY(), vector.getZ());

        return false;
    }

    public boolean moveTo(V3 targetV3) {
        double x = targetV3.getX();
        double y = targetV3.getY();
        double z = targetV3.getZ();

        AxisAlignedBB box = AxisAlignedBB.of(x, y, z, x, y, z);
        loc = getEntityV3(entity);

        V3 vector = loc.clone().subtract(targetV3).normalize().multiply(-0.01);
        vector.add(loc);

        float yaw = getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        boolean intersects = entity.getEntityBoundingBox().intersects(box);
        if (intersects) return true;

        entity.teleport(vector.getX(), vector.getY(), vector.getZ());

        return false;
    }

    protected static float getYaw(V3 v1, V3 v2) {
        double dx = v1.getX() - v2.getX();
        double dz = v1.getZ() - v2.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180.0);
    }

    protected static V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }
}
