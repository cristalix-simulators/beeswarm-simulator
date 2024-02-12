package org.matswuuu.bee;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.Getter;
import org.matswuuu.hive.slot.SlotElement;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;

public class BeeManager {
    @Getter
    private static final HashMap<UUID, Bee> bees = new HashMap<>();

    private static boolean converting = false;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            if (converting) convert();
            else move();
        });
    }
    public static void createBee(ModTransfer data) {
        UUID uuid = data.readUUID();
        Bee bee = new Bee(uuid, data.readItem());

        bees.put(uuid, bee);
    }

    public static void move() {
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

        Location loc = new Location(x, y, z).x(x).y(y).z(z).yaw(yaw);

        int i = 0;
        for (Bee bee : bees.values()) {
            int n = i % 10;
            int yawBee = Math.round((yaw - 65 - 25 * n) % 360);
            loc.yaw(yawBee);

            double pi = Math.PI;
            if (bee.getAnimationStep() >= pi * pi * 2) bee.setAnimationStep(1);

            Location sideOffset = loc.multiply(1.65 + i / 10);

            double currentX = x + sideOffset.getX();
            double currentY = y + sideOffset.getY() + 0.7 + Math.sin(bee.getAnimationStep() / 3) * 0.5;
            double currentZ = z + sideOffset.getZ();

            bee.setLocation(new Location(currentX, currentY, currentZ));

            EntityArmorStand entity = bee.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);

            bee.setAnimationStep(bee.getAnimationStep() + 0.01);

            i++;
        }
    }

    public static void updateBee(ModTransfer data) {
        Bee bee = bees.get(data.readUUID());
        bee.setTexture(data.readItem());
    }

    public static void convert(ModTransfer data)     {
        converting = data.readBoolean();
    }

    public static void convert() {
        for (Map.Entry<UUID, Bee> entry : bees.entrySet()) {
            UUID uuid = entry.getKey();
            Bee bee = entry.getValue();

            SlotElement slot = SlotManager.getSlots().get(uuid);
            EntityArmorStand entity = bee.getEntity();

            V3 bLoc = bee.getLocation().toV3();
            V3 sLoc = slot.getMidLoc().toV3();

            if (bLoc.squaredDistance(sLoc) <= 0.01) {
                if (entity.getPrevRotationYaw() >= 360 * 2) bee.moveToPlayer();
                else entity.setYaw(entity.getPrevRotationYaw() + 20);

                return;
            }

            if (bee.isMovingToPlayer()) bee.moveToPlayer();
            else bee.moveToSlot();
        }
    }
}
