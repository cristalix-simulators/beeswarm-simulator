package dev.matswuuu.beeswarm.mod.event.element.donate;

import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import gg.cristalix.enginex.event.ElementEvent;

public class DonateConfirmEvent extends ElementEvent {

    public DonateConfirmEvent(DonateButton element) {
        super(element);
    }

}
