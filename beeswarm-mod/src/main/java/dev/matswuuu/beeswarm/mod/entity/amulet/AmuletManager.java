package dev.matswuuu.beeswarm.mod.entity.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletManager implements Manager {

    Map<String, Amulet> amulets = new HashMap<>();

    @NonFinal
    boolean hide;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(SettingsOptionValueChangedEvent.class, event -> {
            val option = event.getOption();
            if (!option.getKey().equals("hide-amulets")) return;

            hide = option.getValue().getAsBoolean();
            if (hide) amulets.values().forEach(a -> a.getEntity().teleport(0, 0, 0));
        });

        Enginex.registerEvent(GameLoop.class, event -> move());
    }

    // todo: Do animation using enginex Animation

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
        if (hide) return;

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
            val amuletYaw = (yaw + 205 - (25 * size) + 50 * i++) % 360;
            val playerLocation = EntityUtil.getPlayerLocation().setYaw(amuletYaw);

            val animationStep = amulet.getAnimationStep();
            amulet.setAnimationStep(animationStep >= Math.PI * Math.PI * 2 ? 1 : animationStep + 0.01);

            val sideOffset = playerLocation.getDirection().multiply(0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + 1.1 + Math.sin(amulet.getAnimationStep() / 3) * 0.2;
            val currentZ = z + sideOffset.getZ();

            val entity = amulet.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);
        }
    }

}
