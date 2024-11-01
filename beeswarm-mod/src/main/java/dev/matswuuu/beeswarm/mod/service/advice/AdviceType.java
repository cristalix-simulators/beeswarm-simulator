package dev.matswuuu.beeswarm.mod.service.advice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.function.BiConsumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum AdviceType {
    SCREEN_LEFT(
            Palette.GREY_DARK.alpha(0.62), new V3(), new V3(0, 0.5), new V3(16, 0),
            (e, progress) -> {

            }
    ),
    SCREEN_RIGHT(
            Palette.GREY_DARK.alpha(0.62), new V3(), new V3(1, 0.5), new V3(-16, 0),
            (e, progress) -> {

            }
    ),
    SCREEN_BOTTOM(
            Palette.GREY_DARK.alpha(0.62), new V3(), new V3(0.5, 1), new V3(0, -4),
            (e, progress) -> {

            }
    ),

    HUD_RIGHT(
            Palette.BLACK.alpha(0.62), new V3(), new V3(1, 0.55), new V3(-16, 0),
            (e, progress) -> {

            }
    ),
    HUD_BOTTOM(
            Palette.BLACK.alpha(0.62), new V3(0.5, 1), new V3(0.72, 1), new V3(0, -4),
            (e, progress) -> {
                e.setScale(progress);
            }
    );

    Color color;
    V3 origin;
    V3 align;
    V3 pos;
    BiConsumer<AbstractElement<?>, Double> animation;
}
