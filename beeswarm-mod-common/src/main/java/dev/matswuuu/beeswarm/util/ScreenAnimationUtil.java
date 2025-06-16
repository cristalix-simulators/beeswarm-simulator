package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.event.element.GuiScreenCloseEvent;

@UtilityClass
@SuppressWarnings({"rawtypes", "unchecked"})
public class ScreenAnimationUtil {

    public final String OPEN_CLOSE_ID = "open-close";

    public boolean isAnimationEnabled() {
        return BeanInjector.getInstance().get(SettingsService.class)
                .getBoolean(Settings.ENABLE_OPEN_AND_CLOSE_SCREEN_ANIMATIONS);
    }

    public void openAnimated(AbstractGuiScreen screen, AbstractElement element,
                             AnimationClip clip) {
        if (Animation.hasAnimation(element, OPEN_CLOSE_ID)) return;

        open(screen);
        if (isAnimationEnabled()) Animation.play(clip);
    }

    public void closeAnimated(AbstractGuiScreen screen, AbstractElement element,
                              AnimationClip clip) {
        if (Animation.hasAnimation(element, OPEN_CLOSE_ID)) return;

        val modal = screen.getTopOpenedModal();
        if (modal != null) modal.close();

        if (isAnimationEnabled()) {
            Animation.play(clip).onStop(e -> {
                element.setScale(1).setAlpha(1);
                close(screen);
            });
        } else {
            close(screen);
        }
    }

    public void open(AbstractGuiScreen guiScreen) {
        val screen = guiScreen.getScreen();
        guiScreen.resize(screen, Enginex.getMinecraft(), 1, 1);
        Enginex.getMinecraft().displayScreen(screen);
        Enginex.setCurrentScreen(guiScreen);
    }

    public void close(AbstractGuiScreen guiScreen) {
        Enginex.getMinecraft().displayScreen(null);
        guiScreen.fireEvent(new GuiScreenCloseEvent(guiScreen));
        Enginex.setCurrentScreen(null);
    }

    public <T extends AbstractElement> void SCALE_ALPHA_OPEN_SCREEN(AbstractGuiScreen screen, T element) {
        val clip = new AnimationClip<>(element, OPEN_CLOSE_ID, 0.13, EasingFunc.EASE_OUT_CIRC,
                (e, progress) -> e.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        openAnimated(screen, element, clip);
    }

    public <T extends AbstractElement> void SCALE_ALPHA_CLOSE_SCREEN(AbstractGuiScreen screen, T element) {
        val clip = new AnimationClip<>(element, OPEN_CLOSE_ID, 0.13, EasingFunc.EASE_IN_CIRC,
                (e, progress) -> e.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
        );
        closeAnimated(screen, element, clip);
    }

}
