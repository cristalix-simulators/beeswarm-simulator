package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.hive.bee.token.BeeToken;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
public final class  BeeEntity extends AbstractEntity {
    private final UUID uuid;

    private ItemStack texture;

    private long untilStop = 0;
    private long lastToken = 0;
    private double animationStep = 0;

    private boolean movingBack = false;
    private boolean movingToPlayer = false;
    private boolean gathering = false;

    private V3 currentPollen;

    public BeeEntity(ModTransfer data) {
        super(0.015);
        this.uuid = data.readUUID();
        this.texture = data.readItem();

        while (data.getBuffer().nioBuffer().capacity() > 0) {
                String itemName = data.readString().toLowerCase();
                int amount = data.readInt();

                Enginex.log(itemName);
                Enginex.log(amount);
        }


        BeeManager.getBees().add(this);
        // todo: replace with texture
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, ItemStack.of(Item.of(397), 1, 1));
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
        int yawBee = Math.round((yaw - 65 - 25 * (index % 10)) % 360);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;

        double beeY = -Math.sin(Math.toRadians(0));
        double cosPitch = Math.cos(Math.toRadians(0));
        double beeX = -cosPitch * Math.sin(Math.toRadians(yawBee));
        double beeZ = cosPitch * Math.cos(Math.toRadians(yawBee));

        V3 sideOffset = new V3(beeX, beeY, beeZ).multiply(1.65 + index / 10);
        double currentX = x + sideOffset.getX();
        double currentY = y + sideOffset.getY() + 0.7 + Math.sin(animationStep / 3) * 0.5;
        double currentZ = z + sideOffset.getZ();

        // если расстояние большое - постепенно двигаем
        if (movingBack) {
            V3 currentLoc = new V3(currentX, currentY, currentZ);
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

    public void gather() {
        if (gathering) {
            if (entity.getPrevRotationYaw() >= 360 * 2) {
                currentPollen = null;
                gathering = false;
                movingBack = true;
                entity.setYaw(0);
            } else if (currentPollen != null) {
                if (moveTo(currentPollen)) currentPollen = null;
            } else {
                entity.setYaw(entity.getPrevRotationYaw() + 20);
            }

            return;
        }

        gathering = true;
        untilStop = System.currentTimeMillis();

        List<V3> blocks = BeeManager.getBlocks();
        Collections.shuffle(blocks);
        currentPollen = blocks.get(0);
    }

    public boolean stopGather() {
        if (!gathering) return false;

        long current = System.currentTimeMillis();
        if (untilStop <= current - 1_000 * 5) {
            untilStop = 0;
            gathering = false;
            movingBack = true;
            currentPollen = null;

            return false;
        } else {
            untilStop = current;

            return true;
        }
    }

    public void createToken(String name) {
        long current = System.currentTimeMillis();
        if (lastToken <= current - 1_000 * 30) {
            new BeeToken(uuid, name, getEntityV3(entity));
            lastToken = current;
        }
    }
}
