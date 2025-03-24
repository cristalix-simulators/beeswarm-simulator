package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.TextureManager;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.animation.simple.SimpleAnimationBuilder;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.math.V3;

@SuppressWarnings({"rawtypes", "unchecked"})
public class ShopScreen<T extends AbstractElement<?>> extends AnimatedGuiScreen<T> {

    public ShopScreen() {
        setBackgroundImageResource(ResourceLocation.of("shop-bg"));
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
