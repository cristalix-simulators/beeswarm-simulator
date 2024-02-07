package org.matswuuu.bee;

import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.world.World;
import lombok.Getter;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

@Getter
public class Bee {
    private static final EntityPlayerSP client = Enginex.getPlayer();
    private final UUID uuid;
    private final EntityArmorStand entity;

    public Bee(UUID uuid) {
        this.uuid = uuid;

        EntityProvider ep = Enginex.getClientApi().entityProvider();
        World world = Enginex.getWorld();

        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100000));
        entity.setUniqueId(uuid);
        entity.setInvisible(false);
        entity.setMarker(true);
        entity.setSmall(true);
        entity.setSize(0.1f, 0.1f);
        entity.teleport(0, 110, 0);

        world.spawnEntity(entity);
    }

    public void move() {
        EntityPlayer player = Enginex.getPlayer();
        float partialTicks = Enginex.getRenderPartialTicks();

        double prevX = player.getPrevX();
        double prevY = player.getPrevY();
        double prevZ = player.getPrevZ();

        float totalYaw = player.getRotationYawHead();
        float prevYaw = player.getPrevRotationYawHead();

        double x = (player.getX() - prevX) * partialTicks + prevX;
        double y = (player.getY() - prevY) * partialTicks + prevY;
        double z = (player.getZ() - prevZ) * partialTicks + prevZ;

        float rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        float yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        Location loc = new Location()
                .x(player.getX())
                .y(player.getY())
                .z(player.getZ())
                .yaw(yaw);

        int size = BeeManager.getBees().size();
        for (int i = 0; i < size; i++) {
            float yawPet = (yaw + 205 - (25 * size) + 50 * i) % 360;
            loc.yaw(yawPet);

            Location sideOffset = loc.multiply(1.65);

            double currentX = x + sideOffset.getX();
            double currentY = y + sideOffset.getY();
            double currentZ = z + sideOffset.getZ();

            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yawPet);
        }
    }
}
