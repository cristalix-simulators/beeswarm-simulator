package dev.matswuuu.beeswarm.entity.amulet;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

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

        val screen = new AmuletConfirmation();
        val mustClose = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5);
        screen.onPreTick(e -> {
            if (System.currentTimeMillis() >= mustClose) screen.close();
        });

        val keepOldButton = new Button("beeswarm.amulet.keepold", ButtonColor.RED)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        keepOldButton.onLeftClick(e -> {
            screen.close();
            new AdvancedModTransfer().send("bss:amulet_decline");
        });
        screen.createView(previousName, previousLocalizedName, previousBuffs)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(keepOldButton);

        val equipNewButton = new Button("beeswarm.amulet.equipnew", ButtonColor.GREEN)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        equipNewButton.onLeftClick(e -> {
            screen.close();
            new AdvancedModTransfer().send("bss:amulet_confirm");
        });
        screen.createView(name, localizedName, buffs)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(equipNewButton);

        screen.open();
    }

}
