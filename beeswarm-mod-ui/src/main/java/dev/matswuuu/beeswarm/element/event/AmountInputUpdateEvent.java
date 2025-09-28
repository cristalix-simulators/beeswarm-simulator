package dev.matswuuu.beeswarm.element.event;

import dev.matswuuu.beeswarm.element.AmountInput;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.ElementEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmountInputUpdateEvent extends ElementEvent {

    long amount;

    public AmountInputUpdateEvent(AmountInput element, long amount) {
        super(element);
        this.amount = amount;
    }

}
