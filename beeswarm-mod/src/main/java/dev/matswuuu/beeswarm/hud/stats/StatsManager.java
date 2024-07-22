package dev.matswuuu.beeswarm.hud.stats;

import lombok.val;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class StatsManager implements InitializableManager {

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:stats", this::stats);
    }

    private void stats(AdvancedModTransfer data) {
        val stats = data.readString();

        val text = new Text(stats)
                .setLineHeight(22);

        val layout = new GridLayout(LayoutPriority.VERTICAL, 0, 1, 10)
                .addChild(text);

        val scroll = new VerticalScrollView<GridLayout>()
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setSize(new V3(600, 600))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout);

        val carved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(650, 640))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scroll);

        new GuiScreen().addChild(carved).open();
    }

}
