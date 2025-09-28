package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.Enginex;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService implements Manager {

    Map<String, AmuletEntity> amulets = new LinkedHashMap<>();
    SettingsServiceImpl settingsService;

    @NonFinal
    double animationStep;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> {
            val hide = settingsService.getBoolean(Settings.HIDE_AMULETS);
            if (hide) {
                amulets.values().forEach(a -> a.getEntity().teleport(0, 0, 0));
            } else {
                move();
            }
        });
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
            val amuletYaw = (yaw + 205 - (25 * size) + 50 * i++) % 360;
            val playerLocation = EntityUtil.getPlayerLocation().setYaw(amuletYaw);

            animationStep = animationStep >= Math.PI * Math.PI * 2 ? 1 : animationStep + 0.01;

            val sideOffset = playerLocation.getDirection().multiply(0.5);
            val currentX = x + sideOffset.getX();
            val currentY = y + 1.1 + Math.sin(animationStep / 3) * 0.2;
            val currentZ = z + sideOffset.getZ();

            val entity = amulet.getEntity();
            entity.teleport(currentX, currentY, currentZ);
            entity.setYaw(yaw);
        }
    }

    public void updateAmulet(AmuletEntity amulet) {
        val old = amulets.put(amulet.getType(), amulet);
        if (old != null) {
            new EntityDieEvent<>(old).call();
        }
        new EntitySpawnEvent<>(amulet).call();
    }

}
