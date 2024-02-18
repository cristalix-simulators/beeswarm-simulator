package org.matswuuu.hud;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.render.*;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class HealthBar {
    public static void initialize() {
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(true));

        val container = (Container) new Container()
                .setAlign(Relative.BOTTOM);

        val healthBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED.getColor())
                .setOrigin(Relative.CENTER)
                .setPos(new V3(0, -70))
                .setSize(new V3(365, 22));
        healthBar.getText().setShadow(true);

        healthBar.onPreTick(e -> {
            EntityPlayerSP player = Enginex.getPlayer();

            val health = (int) player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            healthBar.setProgress(progress);
            healthBar.getText().setValue("\uE19A " + health);
        });

        container.addChild(healthBar);
        Overlay.add(container);
    }
}
