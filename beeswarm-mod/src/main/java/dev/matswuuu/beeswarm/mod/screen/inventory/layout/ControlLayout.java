package dev.matswuuu.beeswarm.mod.screen.inventory.layout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.inventory.ControlElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class ControlLayout extends VerticalLayout {

    ControlElement selected;

    public ControlLayout() {
        setSpacing(14);
        setOriginX(Relative.LEFT.getX());
        setOriginY(Relative.TOP.getY());
        setAlignX(Relative.RIGHT.getX());
        setAlignY(Relative.TOP.getY());
    }

    public ControlElement addControlElement(String imagePath, Consumer<Boolean> consumer) {
        val element = new ControlElement(imagePath, consumer,
                new V3(40, 48), new V3(48, 48), new V3(56, 48), null);
        element.setCarveCorners(false, true, true, false)
                .setCarveOutlines(true, true, true, false)
                .setTooltip(String.format(I18NPattern.INVENTORY_CONTROL_PATTERN, imagePath));
        element.registerEvent(MouseLeftReleaseEvent.class, event -> setSelected(element));
        addChild(element);
        return element;
    }

    public void setSelected(ControlElement element) {
        if (element.equals(selected)) return;

        if (selected != null) {
            selected.setSelected(false);
            selected.getConsumer().accept(false);
        }

        selected = element;
        element.setSelected(true);
        element.getConsumer().accept(true);
    }

}
