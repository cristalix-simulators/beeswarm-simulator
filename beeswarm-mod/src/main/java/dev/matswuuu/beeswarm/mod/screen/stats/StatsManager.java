package dev.matswuuu.beeswarm.mod.screen.stats;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatsManager implements Manager {

    public static final String STATS_SCREEN_PATH = "/ui/util/stats/stats-screen.json";

    GuiScreen screen;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.STATS_SCREEN_OPEN,
                String.class, this::stats
        );
    }

    private void stats(Collection<String> stats) {
        if (screen == null) screen = (GuiScreen) Enginex.getJsonSerializer().fromJson(STATS_SCREEN_PATH);

        val texts = stats.stream().map(Text::new).toArray(AbstractElement<?>[]::new);
        screen.getElementById("texts-layout")
                .clearChilds()
                .addChild(texts);

        screen.open();
    }

}
