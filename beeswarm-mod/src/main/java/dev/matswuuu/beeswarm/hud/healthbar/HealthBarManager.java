package dev.matswuuu.beeswarm.hud.healthbar;

import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.*;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class HealthBarManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ArmorRender.class, event -> event.setCancelled(true));
    }

    @Override
    public void initialize() {
        val healthBar = new ProgressBar(0, 0, Palette.RED)
                .setCarveSize(2)
                .setPos(new V3(0, -60))
                .setSize(new V3(292, 24))
                .setOriginAndAlign(Relative.BOTTOM);
        healthBar.getText().setShadow(true);

        healthBar.registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val health = (int) player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            healthBar.setProgress(progress);
            healthBar.getText().setValue("\uE19A " + health + "/" + (int) maxHealth);
        });

        Overlay.add(healthBar);
    }

}
