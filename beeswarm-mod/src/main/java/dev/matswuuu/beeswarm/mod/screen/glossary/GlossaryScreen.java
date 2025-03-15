package dev.matswuuu.beeswarm.mod.screen.glossary;

import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryScreen extends BindGuiScreen<Image> {

    List<AbstractGlossaryPage<?>> pages = new ArrayList<>();

    @NonFinal
    int currentIndex;

    public GlossaryScreen(int key) {
        super(key);

        rootElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER);
        addChild(rootElement);
    }

    public void addPage(AbstractGlossaryPage<?> page) {
        pages.add(page);
        page.setEnabled(false);
        rootElement.addChild(page);
    }

    public void move(int index) {
        pages.get(currentIndex).setEnabled(false);
        pages.get(index).setEnabled(true);
        currentIndex = index;
    }

    public void move(AbstractGlossaryPage<?> page) {
        move(pages.indexOf(page));
    }

    @Override
    public void open() {
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.13,
                EasingFunc.EASE_IN_CUBIC,
                (e, progress) -> e.setOriginAndAlign(new V3(0.5, 0.5 + 0.5 * (1 - progress))).setScale(progress)
        );
        ScreenAnimationUtil.openAnimated(this, rootElement, clip);
    }

    @Override
    public void close() {
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.13,
                EasingFunc.EASE_OUT_CUBIC,
                (e, progress) -> e.setOriginAndAlign(new V3(0.5, 0.5 + 0.5 * progress)).setScale(1 - progress)
        );
        ScreenAnimationUtil.closeAnimated(this, rootElement, clip);
    }

}
