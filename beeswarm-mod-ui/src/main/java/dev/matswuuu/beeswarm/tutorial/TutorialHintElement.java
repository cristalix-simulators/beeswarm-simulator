package dev.matswuuu.beeswarm.tutorial;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class TutorialHintElement extends Container {

    final AbstractElement<?> target;
    final Text textElement;
    final Mask mask;
    final Container maskContainer;

    V3 expandSize = new V3(16, 16);

    V3 overrideOrigin;
    V3 overrideAlign;

    @Setter(AccessLevel.PACKAGE)
    TutorialSequence sequence;

    boolean active;

    public TutorialHintElement(AbstractElement<?> target) {
        this.target = target;
        this.textElement = new Text()
                .setAutoSkip(290);
        this.mask = new Mask()
                .setOriginAndAlign(Relative.CENTER)
                .setOutlineColor(Palette.BLUE);
        this.maskContainer = new Container()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(mask, textElement);

        addChild(target, maskContainer);
        childUpdate(target);
        playAppearAnimation();
    }

    private <T extends AbstractElement<T>> void playPulseAnimation(T element) {
        val size = element.getSize();
        SimpleAnimation.playSize(element, size.add(expandSize), 0.36, EasingFunc.EASE_OUT_CUBIC)
                .onComplete(e -> SimpleAnimation.playSize(e, size, 0.36, EasingFunc.EASE_IN_CUBIC).onComplete(this::playPulseAnimation));
    }

    @Override
    protected void childUpdate(AbstractElement<?> child) {
        super.childUpdate(child);
        if (child == target) {
            setSize(child.getSize());
            setOrigin(overrideOrigin == null ? child.getOrigin() : overrideOrigin);
            setAlign(overrideAlign == null ? child.getAlign() : overrideAlign);
            maskContainer.setSize(child.getSize().add(expandSize.add(new V3(8, 8))));
        }
    }

    public TutorialHintElement setText(String text) {
        textElement.setValue(text);
        return this;
    }

    public TutorialHintElement setAutoSkip(double autoSkip) {
        textElement.setAutoSkip(autoSkip);
        return this;
    }

    public TutorialHintElement setTextOriginAndAlign(V3 origin, V3 align) {
        textElement.setOrigin(origin);
        textElement.setAlign(align);
        return this;
    }

    public TutorialHintElement setOverrideOrigin(V3 overrideOrigin) {
        this.overrideOrigin = overrideOrigin;
        childUpdate(target);
        return this;
    }

    public TutorialHintElement setOverrideAlign(V3 overrideAlign) {
        this.overrideAlign = overrideAlign;
        childUpdate(target);
        return this;
    }

    public TutorialHintElement setActive(boolean active) {
        this.active = active;
        mask.setEnabled(active);
        textElement.setEnabled(active);
        return this;
    }

    public void playAppearAnimation() {
        mask.setSize(new V3(10_000, 10_000));
        SimpleAnimation.playSize(
                mask,
                target.getSize().add(new V3(2, 2)),
                0.5,
                Animation.DEFAULT_OUT_ANIMATION
        ).onComplete(this::playPulseAnimation);
    }

}