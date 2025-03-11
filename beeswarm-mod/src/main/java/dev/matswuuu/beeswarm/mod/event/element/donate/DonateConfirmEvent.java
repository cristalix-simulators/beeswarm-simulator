package dev.matswuuu.beeswarm.mod.event.element.donate;

import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.event.ElementEvent;

public class DonateConfirmEvent extends ElementEvent {

    public DonateConfirmEvent(DonateButton element) {
        super(element);
    }

}
