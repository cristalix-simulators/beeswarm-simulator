package dev.matswuuu.beeswarm.element.event;

import dev.matswuuu.beeswarm.element.DurationElement;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.ElementEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DurationUpdateEvent extends ElementEvent {

    long millis;

    public DurationUpdateEvent(DurationElement element) {
        super(element);
        this.millis = element.getMillis();
    }

}
