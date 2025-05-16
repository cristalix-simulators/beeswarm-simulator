package dev.matswuuu.beeswarm.mod.glossary;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryScreen extends BindGuiScreen<Image> {

    public static GlossaryScreen INSTANCE;

    List<AbstractGlossaryPage> pages = new ArrayList<>();
    HorizontalLayout markLayout;

    @NonFinal
    int currentIndex;

    public GlossaryScreen(int key) {
        super(key);
        if (INSTANCE != null) throw new IllegalStateException("Already initialized");
        INSTANCE = this;

         markLayout = new HorizontalLayout()
                 .setSpacing(28)
                 .setPos(new V3(70, 520));

        rootElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(markLayout);
        addChild(rootElement);
    }

    public static void open(String pageName, String key) {
        val page = INSTANCE.getPage(pageName);
        INSTANCE.open();
        INSTANCE.move(INSTANCE.pages.indexOf(page));
        page.trySelect(key);
    }

    private Image getMarkElement(AbstractGlossaryPage page) {
        val index = pages.indexOf(page);
        val mark = page.getMark();
        val markIconImage = new Image(mark + "-icon")
                .setSize(new V3(32, 32))
                .setPos(new V3(8, 18));
        val markImage = new Image(mark)
                .setId(index + "-mark")
                .setScale(1.2)
                .setSize(new V3(48, 70))
                .addChild(markIconImage)
                .setTooltip(String.format(I18NPattern.GLOSSARY_MARK_TOOLTIP_PATTERN, mark));

        markImage.registerEvent(HoverEvent.class, event -> {
            if (currentIndex == index) return;
            SimpleAnimation.playScale(
                    markImage,
                    event.isHover() ? new V3(1.2, 1.3) : new V3(1.2, 1.2),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        });
        markImage.registerEvent(MouseLeftClickEvent.class, event -> move(index));

        return markImage;
    }

    private void select(int pageIndex, boolean selected) {
        pages.get(pageIndex).setEnabled(selected);
        val mark = markLayout.getElementById(pageIndex + "-mark", Image.class);
        SimpleAnimation.playScale(
                mark,
                selected ? new V3(1.2, 1.38) : new V3(1.2, 1.2),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        );
    }

    public void addPage(AbstractGlossaryPage page) {
        pages.add(page);
        page.setEnabled(false);
        rootElement.addChild(page);

        val mark = getMarkElement(page);
        markLayout.addChild(mark);
    }

    public AbstractGlossaryPage getPage(String pageName) {
        return pages.stream()
                .filter(p -> p.getName().equals(pageName))
                .findFirst()
                .orElse(null);
    }

    public void move(int index) {
        select(currentIndex, false);
        currentIndex = index;
        openPage(pages.get(currentIndex));
    }

    public void openPage(AbstractGlossaryPage page) {
        if (page.isPreloaded()) {
            select(currentIndex, true);
        } else {
            ModTransferManager.get().send(MessageChannel.GLOSSARY_PRELOAD_REQUEST, page.getName());
        }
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
