package org.matswuuu.bee;

import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.world.World;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.hive.slot.SlotElement;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class Bee {
    private static final EntityPlayerSP client = Enginex.getPlayer();

    private final UUID uuid;
    private final EntityArmorStand entity;

    private ItemStack texture;
    private Location location;
    private double animationStep = 0;

    private boolean movingToPlayer = false;

    public Bee(UUID uuid, ItemStack texture) {
        this.uuid = uuid;
        this.texture = texture;

        EntityProvider ep = Enginex.getClientApi().entityProvider();
        World world = Enginex.getWorld();

        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setUniqueId(uuid);
        entity.setInvisible(false);
        entity.setMarker(true);
        entity.setSmall(true);
        entity.setInvisible(true);
        entity.setSize(0.1f, 0.1f);
        entity.teleport(0, 110, 0);

        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);

        world.spawnEntity(entity);
    }

    public void moveToSlot() {
        SlotElement slot = SlotManager.getSlots().get(uuid);
        V3 bLoc = location.toV3();
        V3 sLoc = slot.getMidLoc().toV3();

        V3 vector = sLoc.clone().subtract(bLoc).normalize().multiply(0.01);
        bLoc.add(vector);

        move(bLoc);
    }

    public void moveToPlayer() {
        if (!movingToPlayer) {
            new ModTransfer()
                    .writeUUID(uuid)
                    .send("beeswarm:f_convert");
        }

        movingToPlayer = true;
        entity.setYaw(0);

        EntityPlayerSP player = Enginex.getPlayer();
        V3 bLoc = location.toV3();
        V3 pLoc = new Location(player.getX(), player.getY(), player.getZ()).toV3();

        if (bLoc.squaredDistance(pLoc) <= 1) {
            movingToPlayer = false;
            return;
        }

        V3 vector = pLoc.clone().subtract(bLoc).normalize().multiply(0.01);
        bLoc.add(vector);

        move(bLoc);
    }

    private void move(V3 loc) {
        double currentX = loc.getX();
        double currentY = loc.getY();
        double currentZ = loc.getZ();

        location = new Location(currentX, currentY, currentZ);
        entity.teleport(currentX, currentY, currentZ);
    }
}
