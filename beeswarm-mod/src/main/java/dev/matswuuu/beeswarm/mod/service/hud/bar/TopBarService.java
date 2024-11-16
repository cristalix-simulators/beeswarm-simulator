package dev.matswuuu.beeswarm.mod.service.hud.bar;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.top.TopBar;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.Overlay;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopBarService implements Manager {

    @Getter(AccessLevel.NONE)
    final TopBar topBar = new TopBar();

    double pollen;
    double honey;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.OVERLAY_TOP_BAR_UPDATE,
                this::update
        );
    }

    @Override
    public void initialize() {
        Overlay.add(topBar);
    }

    private void update(AdvancedByteBuf data) {
        honey = data.readDouble();
        topBar.getHoneyText()
                .setValue(String.format("\uE32B %s",
                        NumberFormatter.formatNumber(honey)
                ));

        pollen = data.readDouble();
        val capacity = data.readFloat();
        topBar.getPollenBar()
                .setProgress(pollen / capacity)
                .setText(String.format("\uE3C7 %s/%s",
                        NumberFormatter.formatNumber(pollen),
                        NumberFormatter.formatNumber(capacity)
                ));
    }

}

