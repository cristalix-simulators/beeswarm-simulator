package dev.matswuuu.beeswarm.mod.hud.notification.cursor;

import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;

@Component
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CursorNotificationService implements Manager {

    private static final int LIMIT = 20;

    int total;
    boolean enabled;

    private void remove(AbstractElement<?> element) {
        Overlay.remove(element);
        total--;
    }

    public void send(Iterable<String> messages) {
        if (!enabled) return;

        for (val message : messages) {
            if (total >= LIMIT) return;
            total++;

            val text = new Text(message)
                    .setScale(1.16)
                    .setOriginAndAlign(Relative.CENTER);
            text.addFormatter(NumberTextFormatter.numberFormatter(text));

            Overlay.add(text);

            val multiplierX = 1 - RandomUtils.nextDouble(0, 2);
            val multiplierY = RandomUtils.nextDouble(0, 1.8);
            Animation.play(text, "move", 0.8, EasingFunc.EASE_IN_OUT_SINE, (e, progress) ->
                    e.setPosX(70 * progress * multiplierX).setPosY(70 * progress * multiplierY)
            ).onStop(this::remove);
        }
    }

}
