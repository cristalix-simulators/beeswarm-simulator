package org.matswuuu.hud;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.event.render.*;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.HashSet;

public class HudManager {
    private static ScrollView scroll;
    private static GuiScreen guiScreen;

    public static void initialize() {
        HealthBar.initialize();
        Statics.initialize();
        Bind.initialize();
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
            val rect = new CarvedRectangle(2);
            rect.setOrigin(Relative.CENTER.V3()).setColor(Palette.BLUE_LIGHT).setSize(new V3(180.0, 60.0, 0.0));
            scroll.addChild(rect);
        }

        Overlay.add(scroll);
    }
}
