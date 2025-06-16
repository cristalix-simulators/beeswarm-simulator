package dev.matswuuu.beeswarm.hud.notification.cursor;

import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.math.Relative;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CursorNotificationService implements Manager {

    private static final int LIMIT = 20;

    SettingsService settingsService;

    @NonFinal
    int total;

    private void remove(AbstractElement<?> element) {
        Overlay.remove(element);
        total--;
    }

    public void send(Iterable<String> messages) {
        if (!settingsService.getBoolean(Settings.ENABLE_CURSOR_MESSAGE)) return;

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
