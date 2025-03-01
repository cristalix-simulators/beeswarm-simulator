package dev.matswuuu.beeswarm.mod.screen.inventory;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ControlElement extends CarvedRectangle {

    @Getter
    Consumer<Boolean> consumer;
    V3 defaultSize;
    V3 hoverSize;
    V3 selectedSize;
    V3 hiddenSize;

    @NonFinal
    boolean selected;

    public ControlElement(String imagePath, Consumer<Boolean> consumer,
                          V3 defaultSize, V3 hoverSize, V3 selectedSize,
                          V3 hiddenSize) {
        this.consumer = consumer;
        this.defaultSize = defaultSize;
        this.hoverSize = hoverSize;
        this.selectedSize = selectedSize;
        this.hiddenSize = hiddenSize;

        val image = new Image(imagePath)
                .setSize(new V3(28, 28))
                .setOriginAndAlign(Relative.CENTER);

        setSize(defaultSize);
        setColor(Palette.GREY_DARK_62);
        addChild(image);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(HoverEvent.class, event -> {
            if (!selected) {
                SimpleAnimation.playSize(
                        this,
                        event.isHover() ? hoverSize : defaultSize,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        EasingFunc.EASE_OUT_CUBIC);
            }
        });
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        SimpleAnimation.playSize(
                this,
                selected ? selectedSize : isHover ? hoverSize : defaultSize,
                Animation.DEFAULT_ANIMATION_SPEED,
                EasingFunc.EASE_OUT_CUBIC
        );
    }

    @Override
    public ControlElement setEnabled(boolean enabled) {
        if (enabled) super.setEnabled(true);

        val target = enabled ?
                selected ?
                        selectedSize :
                            isHover ? hoverSize : defaultSize
                : hiddenSize;

        SimpleAnimation.playWithBuilder(
                this,
                "enable",
                Animation.DEFAULT_ANIMATION_SPEED / 2,
                EasingFunc.EASE_OUT_CUBIC,
                builder -> {
                    builder.setAlpha(enabled ? 1 : 0);
                    builder.setSize(target);
                }
        ).onStop(e -> {
            if (!enabled) setEnabled(false);
        });
        return this;
    }

}
