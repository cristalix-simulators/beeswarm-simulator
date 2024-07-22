package dev.matswuuu.beeswarm.utils.elements;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScrollSelector<T> extends CarvedRectangle {

    final List<BiConsumer<ScrollSelector<T>, T>> scrollListeners = new ArrayList<>();
    final List<T> values;

    Text textElement;
    int currentIndex;

    public ScrollSelector(List<T> values) {
        Objects.requireNonNull(values, "Values must not be null");
        if (values.isEmpty()) throw new IllegalArgumentException("Values must not be empty");
        this.values = values;
        currentIndex = values.size() - 1;

        val leftImage = new Image("enginex:textures/drop_down_arrow")
                .setSize(new V3(25, 25))
                .setRotation(new V3(0, 0, 90))
                .setOriginAndAlign(Relative.CENTER);
        val leftButton = new Button()
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(leftImage);
        leftButton.onLeftClick(e -> scroll(-1));
        leftButton.onHover((e, state) -> e.getScale().set(state ? 1.1 : 1));

        val rightImage = new Image("enginex:textures/drop_down_arrow")
                .setSize(new V3(25, 25))
                .setRotation(new V3(0, 0, 270))
                .setOriginAndAlign(Relative.CENTER);
        val rightButton = new Button()
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(rightImage);
        rightButton.onLeftClick(e -> scroll(1));
        rightButton.onHover((e, state) -> e.getScale().set(state ? 1.1 : 1));

        scroll(0);

        setColor(ButtonColor.BLUE.getDefaultColor());
        addChild(leftButton, rightButton);
    }

    private void scroll(int index) {
        if ((values.size() == 1) && (index != 0)) return;

        currentIndex += index;
        val lastIndex = values.size() - 1;

        if (currentIndex < 0) currentIndex = lastIndex;
        else if (currentIndex > lastIndex) currentIndex = 0;

        for (val c : scrollListeners)
            c.accept(this, values.get(currentIndex));

        createText();
    }

    private void createText() {
        if ((textElement != null) && (values.size() > 1)) {
            Animation.stop(textElement);
            val leftClip = Animation.play(textElement, "left", 0.3, (e, progress) -> {
                e.getScale().set(1 - progress);
                e.getPos().setX(-50 * progress);
            });
            leftClip.onComplete(this::removeChild);
        }

        val value = values.get(currentIndex);
        val text = value instanceof Number ?
                Utils.formatNumber(((Number) value).doubleValue()) : value.toString();
        textElement = (Text) new Text(text).setOriginAndAlign(Relative.CENTER);
        addChild(textElement);

        if (values.size() > 1) {
            Animation.play(textElement, "right", 0.3, (e, progress) -> {
                e.getScale().set(progress);
                e.getPos().setX(50 - 50 * progress);
            });
        }
    }

    public T getSelected() {
        return values.get(currentIndex);
    }

    public void setSelected(int index) {
        currentIndex = index;
        scroll(0);
    }

    public void onScroll(BiConsumer<ScrollSelector<T>, T> consumer) {
        scrollListeners.add(consumer);
    }

}
