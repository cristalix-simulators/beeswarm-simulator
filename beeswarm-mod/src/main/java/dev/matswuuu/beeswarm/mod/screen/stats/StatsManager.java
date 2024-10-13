package dev.matswuuu.beeswarm.mod.screen.stats;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;

public class StatsManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.STATS_SCREEN_OPEN,
                String.class, this::stats
        );
    }

    private void stats(Collection<String> stats) {
        val text = new Text(stats).setLineHeight(22);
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
