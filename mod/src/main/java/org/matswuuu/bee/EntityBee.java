package org.matswuuu.bee;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.entity.EntityAbstract;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class EntityBee extends EntityAbstract {
    private final UUID uuid;

    private ItemStack texture;

    private double animationStep = 0;
    private boolean movingBack = false;
    private boolean movingToPlayer = false;

    public EntityBee(UUID uuid, ItemStack texture) {
        this.uuid = uuid;

        this.texture = texture;
    }

    public void follow() {
        float partialTicks = Enginex.getRenderPartialTicks();

        EntityPlayerSP player = Enginex.getPlayer();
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

        int index = BeeManager.getBees().indexOf(this);

        int n = index % 10;
        int yawBee = Math.round((yaw - 65 - 25 * n) % 360);

        double pi = Math.PI;
        if (animationStep >= pi * pi * 2) animationStep = 1;

        V3 bLoc = new V3(x, y, z);
        V3 sideOffset = bLoc.multiply(1.65 + index / 10);

        double currentX = x; // + sideOffset.getX();
        double currentY = y /* + sideOffset.getY()*/ + 0.7 + Math.sin(animationStep / 3) * 0.5;
        double currentZ = z; // + sideOffset.getZ();

        V3 currentLoc = new V3(currentX, currentY, currentZ);
        AxisAlignedBB box = AxisAlignedBB.of(
                currentX, currentY, currentZ,
                currentX, currentY, currentZ
        );

        // если расстояние большое - постепенно двигаем
        if (movingBack) {
            if (moveTo(currentLoc)) movingBack = false;
            return;
        }

        entity.teleport(currentX, currentY, currentZ);
        entity.setYaw(yaw);

        animationStep += 0.01;
    }

    public void convert() {
        if (movingToPlayer) {
            // если пчела прилетела к игроку
            if (moveTo(Enginex.getPlayer())) {
                movingToPlayer = false;

                new ModTransfer()
                        .writeUUID(uuid)
                        .send("beeswarm:f_convert");
            }

            return;
        }

        V3 sLoc = SlotManager.getSlots().get(uuid).getMidV3();

        AxisAlignedBB sBox = AxisAlignedBB.of(
                sLoc.getX() - 0.5, sLoc.getY() - 0.5, sLoc.getZ() - 0.5,
                sLoc.getX(), sLoc.getY(), sLoc.getZ()
        );

        loc = getEntityV3(entity);

        V3 vector = loc.clone().subtract(sLoc).normalize().multiply(-0.01);
        vector.add(loc);

        boolean intersects = entity.getEntityBoundingBox().intersects(sBox);
        if (intersects) {
            if (entity.getPrevRotationYaw() >= 360 * 2) movingToPlayer = true;
            else entity.setYaw(entity.getPrevRotationYaw() + 20);

            return;
        }

        float yaw = getYaw(loc, sLoc);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

//            for (Bee bee : bees.values()) {
//        EntityArmorStand entity = bee.getEntity();
//
//        if (bee.isGathering()) {
//            if (entity.getPrevRotationYaw() >= 360 * 2) {
//                bee.setGathering(false);
//                entity.setYaw(0);
//            }
//            else entity.setYaw(entity.getPrevRotationYaw() + 20);
//            continue;
//        }
//
//        bee.setGathering(true);
//
//        V3 v3 = blocks.stream().findFirst().orElse(new V3());
//        entity.teleport(v3.getX(), v3.getY() + 0.5, v3.getZ());
//    }
}
