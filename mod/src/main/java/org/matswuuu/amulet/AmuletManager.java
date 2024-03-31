    package org.matswuuu.amulet;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletManager implements EntityManager {
    Map<String, Amulet> amulets = new HashMap<>();

    public AmuletManager(WorldsManager worldsManager) {
        Enginex.registerEvent(GameLoop.class, event -> move());

        ModTransfer.registerChannel("bss:equip_amulet", this::createEntity);

        worldsManager.onWorldChange(this::changeWorld);
    }

    private void changeWorld(World previousWorld, World currentWorld) {
        for (val amulet : amulets.values())
            amulet.createEntity();
    }

    @Override
    public void createEntity(ModTransfer data) {
        val type = data.readString();
        val texture = data.readItem();

        if (amulets.containsKey(type))
            amulets.remove(type).remove();

        amulets.put(type, new Amulet(texture));
    }

    private void move() {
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
            val amulet = entries.get(i);

            val sideOffset = multiply(amuletYaw,0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + sideOffset.getY() + 1;
            val currentZ = z + sideOffset.getZ();

            val entity = amulet.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);
        }
    }

    public V3 multiply(float yaw, double m) {
        val radians = Math.toRadians(yaw);
        val x = -Math.sin(radians);
        val z = Math.cos(radians);

        return new V3(x, 0, z).multiply(m);
    }
}
