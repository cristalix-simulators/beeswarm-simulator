package dev.matswuuu.beeswarm.hud;

import dev.xdark.clientapi.event.render.*;
import lombok.val;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class HealthBarManager implements InitializableManager {

    @Override
    public void initialize() {
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ArmorRender.class, event -> event.setCancelled(true));

        val healthBar = new ProgressBar(0, 0, Palette.RED.getColor());
        healthBar.setCarveSize(2)
                .setPos(new V3(0, -65))
                .setSize(new V3(285, 22))
                .setOriginAndAlign(Relative.BOTTOM);
        healthBar.getText().setShadow(true);
        healthBar.onPreTick(e -> {
            val player = Enginex.getPlayer();
            val health = (int) player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            healthBar.setProgress(progress);
            healthBar.getText().setValue("\uE19A " + health);
        });

        Overlay.add(healthBar);
    }

}
