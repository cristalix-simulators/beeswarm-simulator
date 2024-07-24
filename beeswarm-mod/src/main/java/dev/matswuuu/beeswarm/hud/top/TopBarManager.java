package dev.matswuuu.beeswarm.hud.top;

import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.ChatScreen;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBarManager implements Manager {

    TopBar topBar = new TopBar();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:update_overlay", this::update);
    }

    @Override
    public void initialize() {
        Overlay.add(topBar);
    }

    private void update(AdvancedByteBuf data) {
        val honey = data.readDouble();
        topBar.getHoneyText()
                .setValue("\uE32B " + Utils.formatNumber(honey));

        val pollen = data.readDouble();
        val capacity = data.readDouble();
        topBar.getPollenBar()
                .setProgress(pollen / capacity)
                .setText("\uE3C7 " + Utils.formatNumber(pollen) + "/" + Utils.formatNumber(capacity));
    }

}

