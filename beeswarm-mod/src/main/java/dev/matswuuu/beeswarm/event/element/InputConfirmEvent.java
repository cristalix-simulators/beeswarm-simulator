package dev.matswuuu.beeswarm.event.element;

import dev.matswuuu.beeswarm.element.InputConfirmRectangle;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.event.ElementEvent;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class InputConfirmEvent extends ElementEvent {

    int amount;

    public InputConfirmEvent(AbstractElement<InputConfirmRectangle> element, int amount) {
        super(element);
        this.amount = amount;
    }

}
