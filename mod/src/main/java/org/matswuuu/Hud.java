package org.matswuuu;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.*;
import dev.xdark.clientapi.gui.ingame.ChatScreen;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import dev.xdark.clientapi.render.ScaledResolution;
import dev.xdark.clientapi.settings.KeyBinding;
import javafx.scene.paint.Color;
import lombok.Getter;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;

public class Hud {
    private static Text honeyText;
    private static ProgressBar pollenBar;

    private static ScrollView scroll;
    private static GuiScreen guiScreen;

    public static void initialize() {
        createHealthBar();
        createEntries();

        for (int i = 1; i <= 5; i++) createBind(i);

        Enginex.registerEvent(KeyPress.class, event -> {
            switch (event.getKey()) {
                case 2: // 1
                    new ModTransfer().send("beeswarm:sprinkler");
                    break;
                case 18: // E
                    test();
                    break;
            }
        });

        Enginex.registerEvent(ScreenDisplay.class, event -> {
   //         if ((event.getScreen() instanceof InventorySurvivalScreen)) event.setCancelled(true);
        });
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
                .setPos(new V3(0, -70))
                .setSize(new V3(365, 22));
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

    private static void createBind(int index) {
        Text text = (Text) new Text(String.valueOf(index))
                .setSize(new V3(15, 15))
                .setPos(new V3(-5, -5))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        CarvedRectangle rectangle = (CarvedRectangle) new CarvedRectangle(2)
                .setOriginAndAlign(Relative.BOTTOM)
                .setSize(new V3(45, 45))
                .setPos(new V3(-210 + 70 * index, -10))
                .setColor(Palette.BLACK.alpha(0.62))
                .addChild(text);

        Overlay.add(rectangle);
    }

    private static void createEntries() {
        honeyText = (Text) new Text()
                .setValue("0")
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);

        CarvedRectangle honeyRectangle = (CarvedRectangle) new CarvedRectangle(3)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 25))
                .setPos(new V3(-100, 20))
                .addChild(honeyText);

        pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED.alpha(0.8))
                .setCarveSize(3)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.GREEN_LIGHT.alpha(0.8))
                .setSize(new V3(150, 25))
                .setPos(new V3(100, 20));

        pollenBar.getText().setShadow(true);

        Overlay.add(honeyRectangle, pollenBar);
    }

    public static void updateHoney(ModTransfer data) {
        honeyText.setValue(data.readString() + ".");
    }
    public static void updatePollen(ModTransfer data) {
        long pollen = data.readLong();
        long capacity = data.readLong();

        double progress = (double) pollen / capacity;

        pollenBar.setProgress(progress);
        pollenBar.setText(data.readString() + "/" + data.readString());
    }

    private static void test() {
        if (scroll != null) {
            Overlay.remove(scroll);
            guiScreen.close();

            scroll = null;
            return;
        }

        guiScreen = (GuiScreen) new GuiScreen().setAlpha(0);
        guiScreen.open();

        scroll = (ScrollView) new ScrollView()
                .setAlign(Relative.RIGHT)
                .setOrigin(Relative.RIGHT)
                .setSize(new V3(200.0, 400.0, 0.0))
                .setColor(Palette.BLUE_LIGHT);


        for (int i = 0; i < 10; i++) {
            CarvedRectangle rect = new CarvedRectangle(2);
            rect.setOrigin(Relative.CENTER.V3()).setColor(Palette.BLUE_LIGHT).setSize(new V3(180.0, 60.0, 0.0));
            scroll.addChild(rect);
        }

        Overlay.add(scroll);
    }
}
