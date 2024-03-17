package org.matswuuu.amulet;

import dev.xdark.clientapi.ClientApi;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.RenderTickPre;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletManager {
    Map<String, EntityArmorStand> amulets = new HashMap<>();

    public AmuletManager() {
        Enginex.registerEvent(GameLoop.class, event -> movePet());

        ModTransfer.registerChannel("bss:create_amulet", this::createAmulet);
    }

    private void movePet() {
        val partialTicks = Enginex.getRenderPartialTicks();

        val player = Enginex.getPlayer();
        val prevX = player.getPrevX();
        val prevY = player.getPrevY();
        val prevZ = player.getPrevZ();

        val totalYaw = player.getRotationYawHead();
        val prevYaw = player.getPrevRotationYawHead();

        val playerX = player.getX();
        val playerY = player.getY();
        val playerZ = player.getZ();

        val x = (playerX - prevX) * partialTicks + prevX;
        val y = (playerY - prevY) * partialTicks + prevY;
        val z = (playerZ - prevZ) * partialTicks + prevZ;
        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val size = amulets.size();
        val entries = new ArrayList<>(amulets.values());
        for (int i = 0; i < size; i++) {
            val amuletYaw = (yaw + 245 - (25 * size) + 35 * i) % 360;
            val entity = entries.get(i);

            val sideOffset = multiply(amuletYaw,0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + sideOffset.getY() + 1;
            val currentZ = z + sideOffset.getZ();

            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);
        }
    }

    private void createAmulet(ModTransfer data) {
        val type = data.readString();
        val texture = data.readItem();
        val entity = createArmorStand();
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);

        amulets.put(type, entity);
    }

    private void updateAmulet(ModTransfer data) {
        val type = data.readString();
        val texture = data.readItem();

        val entity = amulets.get(type);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
    }

    private EntityArmorStand createArmorStand() {
        val ep = Enginex.getClientApi().entityProvider();
        val textureStand = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, Enginex.getWorld());
        textureStand.setNoGravity(false);
        textureStand.setEntityId((int) (-Math.random() * 100_000));
        textureStand.setInvisible(true);
        textureStand.setSmall(true);
        textureStand.setSize(2f, 2f);

        Enginex.getWorld().spawnEntity(textureStand);

        return textureStand;
    }

    public V3 multiply(float yaw, double m) {
        val radians = Math.toRadians(yaw);
        val x = -Math.sin(radians);
        val z = Math.cos(radians);

        val loc = new V3(x, 0, z);
        return loc.multiply(m);
    }
}
