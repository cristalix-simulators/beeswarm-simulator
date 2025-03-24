package dev.matswuuu.beeswarm.mod.amulet.element.confirmation;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;

@Component
public class AmuletConfirmationScreenManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.AMULET_CONFIRMATION_SCREEN_OPEN,
                AmuletConfirmationScreen.class, this::open
        );
    }

    private void open(AmuletConfirmationScreen screen) {
        // fix instant screen close if another was opened
        val current = Enginex.getCurrentScreen();
        if (current != null) Animation.stop(current);
        Enginex.getMinecraft().displayScreen(null);
        Enginex.setCurrentScreen(null);

        Enginex.getTimerManager().after(1, self -> {
            if (!(Enginex.getCurrentScreen() instanceof AmuletConfirmationScreen))
                screen.open();
        });
    }

}
