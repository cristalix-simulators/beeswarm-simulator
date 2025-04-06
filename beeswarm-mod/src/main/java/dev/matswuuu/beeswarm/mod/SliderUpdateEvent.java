package dev.matswuuu.beeswarm.mod;

import lombok.Getter;
import ru.cristalix.enginex.event.ElementEvent;

@Getter
public class SliderUpdateEvent extends ElementEvent {

    private final double progress;

    public SliderUpdateEvent(TestSlider element, double progress) {
        super(element);
        this.progress = progress;
    }

}