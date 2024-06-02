    package org.matswuuu.entity.amulet;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletManager implements InitializableManager {

    Map<String, Amulet> amulets = new HashMap<>();
    EntityManager entityManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:equip_amulet", this::createAmulet);
        AdvancedModTransfer.registerChannel("bss:open_amulet_menu", this::open);
    }

    public void createAmulet(AdvancedModTransfer data) {
        val type = data.readString();
        val texture = data.readItem();

        if (amulets.containsKey(type)) {
            val amulet = amulets.remove(type);
            entityManager.removeEntity(amulet);
        }

        val amulet = new Amulet(texture);
        Enginex.registerEvent(GameLoop.class, event -> move());

        amulets.put(type, amulet);
        entityManager.addEntity(amulet);
    }

    private void move() {
        val partialTicks = Enginex.getRenderPartialTicks();

        val player = Enginex.getPlayer();
        val prevX = player.getPrevX();
        val prevY = player.getPrevY();
        val prevZ = player.getPrevZ();

        val playerX = player.getX();
        val playerY = player.getY();
        val playerZ = player.getZ();

        val x = (playerX - prevX) * partialTicks + prevX;
        val y = (playerY - prevY) * partialTicks + prevY;
        val z = (playerZ - prevZ) * partialTicks + prevZ;

        val totalYaw = player.getRotationYawHead();
        val prevYaw = player.getPrevRotationYawHead();
        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val size = amulets.size();
        int i = 0;
        for (val amulet : amulets.values()) {
            val amuletYaw = (yaw + 245 - (25 * size) + 35 * i) % 360;

            val radians = Math.toRadians(amuletYaw);
            val xSin = -Math.sin(radians);
            val zCos = Math.cos(radians);

            val sideOffset = new V3(xSin, 0, zCos).multiply(0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + sideOffset.getY() + 1.5;
            val currentZ = z + sideOffset.getZ();

            val entity = amulet.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);

            i++;
        }
    }

    private void open(AdvancedModTransfer data) {
        val previousName = data.readString();
        val previousLocalizedName = data.readString();
        val previousBuffs = data.readStringArray();

        val name = data.readString();
        val localizedName = data.readString();
        val buffs = data.readStringArray();

        new AmuletConfirmation()
                .createView(previousName, previousLocalizedName, previousBuffs)
                .createView(name, localizedName, buffs)
                .open();
    }

}
