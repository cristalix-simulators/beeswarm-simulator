package dev.matswuuu.beeswarm.mod.screen.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.AmuletConfirmationScreenReader;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;

public class AmuletConfirmationScreenManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.AMULET_CONFIRMATION_SCREEN_OPEN,
                AmuletConfirmationScreen.class, this::open
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new AmuletConfirmationScreenReader());
    }

    private void open(AmuletConfirmationScreen screen) {
        // fix instant screen close if another was opened
        val current = Enginex.getCurrentScreen();
        if (current != null) Animation.stop(current);
        Enginex.getMinecraft().displayScreen(null);
        Enginex.setCurrentScreen(null);

        if (!(Enginex.getCurrentScreen() instanceof AmuletConfirmationScreen))
            screen.open();
    }

}
