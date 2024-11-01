package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.util.math.V3;

public class ShopScreen extends AnimatedGuiScreen<Image> {

    @Override
    public void open() {
        if (Enginex.getCurrentScreen() != null) return;

        val clip = new AnimationClip<>(
                mainElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.15,
                EasingFunc.EASE_IN_CUBIC,
                AbstractElement::setAlpha
        );
        ScreenAnimationUtil.openAnimated(this, mainElement, clip);
    }

    @Override
    public void close() {
        val clip = new AnimationClip<>(
                mainElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.15,
                EasingFunc.EASE_OUT_CUBIC,
                (e, progress) -> e.setAlpha(1 - progress)
        );
        ScreenAnimationUtil.closeAnimated(this, mainElement, clip);
    }

}
