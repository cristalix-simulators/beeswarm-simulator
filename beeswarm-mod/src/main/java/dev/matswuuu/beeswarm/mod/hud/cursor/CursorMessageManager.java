package dev.matswuuu.beeswarm.mod.hud.cursor;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;

public class CursorMessageManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.SEND_CURSOR_MESSAGE,
                String.class, this::send
        );
    }

    public void send(Collection<String> messages) {
        for (val message : messages) {
            val text = new Text(message)
                    .setScale(1.16)
                    .setOriginAndAlign(Relative.CENTER);
            Overlay.add(text);

            val multiplierX = 1 - RandomUtils.nextDouble(0, 2);
            val multiplierY = RandomUtils.nextDouble(0, 1.8);
            Animation.play(text, "move", 0.8, EasingFunc.EASE_IN_OUT_SINE, (e, progress) ->
                    e.setPosX(70 * progress * multiplierX).setPosY(70 * progress * multiplierY)
            ).onComplete(Overlay::remove);
        }
    }

}
