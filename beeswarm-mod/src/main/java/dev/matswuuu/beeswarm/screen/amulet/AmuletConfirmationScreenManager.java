package dev.matswuuu.beeswarm.screen.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;

public class AmuletConfirmationScreenManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.AMULET_CONFIRMATION_SCREEN_OPEN,
                AmuletConfirmationScreen.class, this::open
        );
    }

    private void open(AmuletConfirmationScreen screen) {
        if (!(Enginex.getCurrentScreen() instanceof AmuletConfirmationScreen))
            screen.open();
    }

}
