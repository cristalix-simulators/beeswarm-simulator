package dev.matswuuu.beeswarm.event.element;

import dev.matswuuu.beeswarm.element.Input;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.event.ElementEvent;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InputTextValidateEvent extends ElementEvent {

    String text;
    String validatedText;

    public InputTextValidateEvent(Input element, String text) {
        super(element);
        this.text = text;
        this.validatedText = text;
    }

    public void setValidatedText(String validatedText) {
        this.text = text;
        this.validatedText = validatedText;
    }

}
