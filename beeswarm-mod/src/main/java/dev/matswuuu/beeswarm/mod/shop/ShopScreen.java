package dev.matswuuu.beeswarm.mod.shop;

import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.util.ScreenAnimationUtil;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.AbstractElement;

@SuppressWarnings({"rawtypes", "unchecked"})
public class ShopScreen<T extends AbstractElement<?>> extends AnimatedGuiScreen<T> {

    public ShopScreen() {
        ImageUtil.setBackgroundImage(this, "shop-bg");
        setUseVanillaBackgroundFormat(false);
        setHasImageBackground(true);
    }

    @Override
    public void open() {
        if (Enginex.getCurrentScreen() != null) return;

        val clip = new AnimationClip<>(
                (AbstractElement) rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                Animation.DEFAULT_ANIMATION_SPEED,
                EasingFunc.EASE_IN_CUBIC,
                (e, progress) -> e.setAlpha(Math.min(1, 0.5 + progress))
        );
        ScreenAnimationUtil.openAnimated(this, rootElement, clip);
    }

    @Override
    public void close() {
        val clip = new AnimationClip<>(
                (AbstractElement) rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                Animation.DEFAULT_ANIMATION_SPEED,
                EasingFunc.EASE_OUT_CUBIC,
                (e, progress) -> e.setAlpha(Math.min(0.5, 1 - progress))
        );
        ScreenAnimationUtil.closeAnimated(this, rootElement, clip);
    }

}
