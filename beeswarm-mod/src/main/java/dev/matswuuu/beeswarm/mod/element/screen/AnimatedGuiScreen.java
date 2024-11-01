package dev.matswuuu.beeswarm.mod.element.screen;

import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.GuiScreen;

import java.util.function.BiConsumer;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AnimatedGuiScreen<T extends AbstractElement<T>> extends GuiScreen {

    T mainElement;

    BiConsumer<GuiScreen, T> openAnimation;
    BiConsumer<GuiScreen, T> closeAnimation;

    public AnimatedGuiScreen() {
        openAnimation = ScreenAnimationUtil::SCALE_ALPHA_OPEN_SCREEN;
        closeAnimation = ScreenAnimationUtil::SCALE_ALPHA_CLOSE_SCREEN;
    }

    @Override
    public void open() {
        openAnimation.accept(this, mainElement);
    }

    @Override
    public void close() {
        closeAnimation.accept(this, mainElement);
    }

}
