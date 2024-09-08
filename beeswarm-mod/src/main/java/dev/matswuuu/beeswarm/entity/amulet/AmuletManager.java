package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletManager implements Manager {

    Map<String, Amulet> amulets = new HashMap<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> move());
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.AMULET_EQUIP,
                this::createAmulet
        );
    }

    public void createAmulet(AdvancedByteBuf data) {
        val type = data.readString();
        val amuletName = data.readString();

        if (amulets.containsKey(type))
            new EntityDieEvent<>(amulets.remove(type)).call();

        val texture = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", amuletName)
                .get();
        val amulet = Amulet.builder()
                .width(0.1F)
                .height(0.1F)
                .texture(texture)
                .build();

        amulets.put(type, amulet);
        new EntitySpawnEvent<>(amulet).call();
    }

    private void move() {
        val player = Enginex.getPlayer();
        val prevX = player.getPrevX();
        val prevY = player.getPrevY();
        val prevZ = player.getPrevZ();

        val partialTicks = Enginex.getRenderPartialTicks();
        val x = (player.getX() - prevX) * partialTicks + prevX;
        val y = (player.getY() - prevY) * partialTicks + prevY;
        val z = (player.getZ() - prevZ) * partialTicks + prevZ;

        val totalYaw = player.getRotationYawHead();
        val prevYaw = player.getPrevRotationYawHead();
        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val size = amulets.size();
        var i = 0;
        for (val amulet : amulets.values()) {
            val amuletYaw = (yaw + 245 - (25 * size) + 35 * i) % 360;

            val radians = Math.toRadians(amuletYaw);
            val xSin = -Math.sin(radians);
            val zCos = Math.cos(radians);

            val sideOffset = new V3(xSin, 0, zCos).multiply(0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + sideOffset.getY() + 0.5;
            val currentZ = z + sideOffset.getZ();

            val entity = amulet.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);

            i++;
        }
    }

}
