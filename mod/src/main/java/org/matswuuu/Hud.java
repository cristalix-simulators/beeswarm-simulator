package org.matswuuu;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.render.*;
import lombok.Getter;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class Hud {
    private static CarvedRectangle honeyRectangle;
    private static CarvedRectangle pollenRectangle;

    public static void initialize() {
        createHealthBar();
        createEntries();
    }

    private static void createHealthBar() {
        Enginex.registerEvent(HealthRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(AirBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HungerRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(ExpBarRender.class, event -> event.setCancelled(true));
        Enginex.registerEvent(HotbarRender.class, event -> event.setCancelled(true));

        Container container = (Container) new Container()
                .setAlign(Relative.BOTTOM);

        ProgressBar healthBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED.getColor())
                .setOrigin(Relative.CENTER)
                .setPos(new V3(0, -60))
                .setSize(new V3(365, 25));
        healthBar.getText().setShadow(true);

        healthBar.onPreTick(e -> {
            EntityPlayerSP player = Enginex.getPlayer();

            int health = (int) player.getHealth();
            double maxHealth = player.getMaxHealth();
            double progress = health / maxHealth;

            healthBar.setProgress(progress);
            healthBar.getText().setValue("\uE19A " + health);
        });

        container.addChild(healthBar);
        Overlay.add(container);
    }

    private static void createEntries() {
        Text text = (Text) new Text()
                .setShadow(true)
                .setAlign(Relative.CENTER)
                .setOrigin(Relative.CENTER);
        text.setValue("123/123");

        honeyRectangle = (CarvedRectangle) new CarvedRectangle(3)
                .setAlign(Relative.TOP)
                .setOrigin(Relative.TOP)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 25))
                .setPos(new V3(-100, 20))
                .addChild(text);

        ProgressBar pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED.getColor())
                .setAlign(Relative.TOP)
                .setOrigin(Relative.TOP)
                .setColor(Palette.GREEN_LIGHT.alpha(0.62))
                .setSize(new V3(150, 25))
                .setPos(new V3(100, 20));

        pollenBar.getText().setShadow(true);
        pollenBar.setProgress(0.92);
        pollenBar.setText("123/123");

        Overlay.add(honeyRectangle, pollenBar);
    }

    public static void updateHoney(ModTransfer data) {
        double honey = data.readDouble();
    }
    public static void updatePollen(ModTransfer data) {}
}
