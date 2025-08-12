package dev.matswuuu.beeswarm.glossary;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.BindGuiScreen;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.util.ScreenAnimationUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryMenu extends BindGuiScreen<Image> {

    List<AbstractGlossaryPage> pages = new ArrayList<>();
    HorizontalLayout markLayout;

    @NonFinal
    int currentIndex = -1;

    public GlossaryMenu() {
        super(Bind.GLOSSARY_BIND.getKeyCode());

        markLayout = new HorizontalLayout()
                 .setSpacing(28)
                 .setPos(new V3(70, 520));

        rootElement = new Image()
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(markLayout);
        ImageUtil.setTexture(rootElement, "book");
        addChild(rootElement);
    }

    private Image getMarkElement(AbstractGlossaryPage page) {
        val index = pages.indexOf(page);
        val mark = page.getMark();
        val markIconImage = new Image()
                .setSize(new V3(32, 32))
                .setPos(new V3(8, 18));
        ImageUtil.setTexture(markIconImage, page.getName() + "-icon");
        val markImage = new Image()
                .setId(index + "-mark")
                .setScale(1.2)
                .setSize(new V3(48, 70))
                .addChild(markIconImage)
                .setTooltip(String.format(I18NPattern.GLOSSARY_MARK_TOOLTIP_PATTERN, mark));
        ImageUtil.setTexture(markImage, mark);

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
        if (pageIndex == -1) return;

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
        val index = pages.indexOf(page);
        if (index != currentIndex) return;

        if (page.isLoaded()) {
            select(currentIndex, true);
        } else {
            ModTransferManager.get().send(MessageChannel.GLOSSARY_LOAD_REQUEST, page.getName());
        }
    }

    @Override
    public void open() {
        if (currentIndex == -1) {
            move(0);
        }

        this.key = Bind.GLOSSARY_BIND.getKeyCode();
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.13,
                EasingFunc.EASE_IN_CUBIC,
                (e, progress) -> e.setOriginAndAlign(new V3(0.5, 0.5 + 0.5 * (1 - progress))).setScale(progress)
        );
        ScreenAnimationUtil.openAnimated(this, rootElement, clip);
    }

    public void open(String pageName) {
        open();
        val page = getPage(pageName);
        move(pages.indexOf(page));
    }

    public void open(String pageName, String key) {
        open();
        val page = getPage(pageName);
        move(pages.indexOf(page));
        page.select(key);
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
