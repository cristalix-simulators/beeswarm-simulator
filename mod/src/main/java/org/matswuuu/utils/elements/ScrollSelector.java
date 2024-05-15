package org.matswuuu.utils.elements;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScrollSelector<T> extends CarvedRectangle {

    final List<T> values;

    Text text;
    int currentIndex;

    public ScrollSelector(List<T> values) {
        if (values.isEmpty()) throw new IllegalArgumentException("Values must not be empty");
        this.values = values;
        currentIndex = values.size() - 1;

        createText();
        val leftImage = new Image("enginex:textures/drop_down_arrow")
                .setSize(new V3(25, 25))
                .setRotation(new V3(0, 0, 90))
                .setOriginAndAlign(Relative.CENTER);
        val leftButton = new Button()
                .setOutline(0)
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(leftImage);
        leftButton.onLeftClick(e -> scroll(-1));

        val rightImage = new Image("enginex:textures/drop_down_arrow")
                .setSize(new V3(25, 25))
                .setRotation(new V3(0, 0, 270))
                .setOriginAndAlign(Relative.CENTER);
        val rightButton = new Button()
                .setOutline(0)
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(rightImage);
        rightButton.onRightClick(e -> scroll(1));

        setColor(ButtonColor.BLUE.getDefaultColor());
        addChild(leftButton, rightButton);
    }

    private void scroll(int index) {
        currentIndex += index;
        val lastIndex = values.size() - 1;

        if (currentIndex < 0) currentIndex = lastIndex;
        else if (currentIndex > lastIndex) currentIndex = 0;

        createText();
    }

    private void createText() {
        if (text != null) {
            val clip = Animation.play(text, "left", 0.2, (e, progress) ->
                    text.getPos().setX(-10 * progress));
            clip.onComplete(this::removeChild);
        }

        text = (Text) new Text(String.valueOf(values.get(currentIndex)))
                .setOriginAndAlign(Relative.CENTER);
        addChild(text);

        Animation.play(text, "right", 0.2, (e, progress) ->
                text.getPos().setX(10 * progress));
    }

    public T getSelected() {
        return values.get(currentIndex);
    }

}
