package dev.matswuuu.beeswarm.mod.element.screen;

import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.screen.type.GuiScreen;

import java.util.function.BiConsumer;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AnimatedGuiScreen<T extends AbstractElement<?>> extends GuiScreen {

    T rootElement;

    BiConsumer<GuiScreen, T> openAnimation;
    BiConsumer<GuiScreen, T> closeAnimation;

    public AnimatedGuiScreen() {
        openAnimation = ScreenAnimationUtil::SCALE_ALPHA_OPEN_SCREEN;
        closeAnimation = ScreenAnimationUtil::SCALE_ALPHA_CLOSE_SCREEN;
    }

    @Override
    public void open() {
        openAnimation.accept(this, rootElement);
    }

    @Override
    public void close() {
        closeAnimation.accept(this, rootElement);
    }

}
