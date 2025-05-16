package dev.matswuuu.beeswarm.mod.element.slider;

import lombok.Getter;
import gg.cristalix.enginex.event.ElementEvent;

@Getter
public class SliderUpdateEvent extends ElementEvent {

    private final double progress;

    public SliderUpdateEvent(TestSlider element, double progress) {
        super(element);
        this.progress = progress;
    }

}
