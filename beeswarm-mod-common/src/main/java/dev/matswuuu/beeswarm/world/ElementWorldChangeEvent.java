package dev.matswuuu.beeswarm.world;

import gg.cristalix.enginex.event.ComponentEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElementWorldChangeEvent extends ComponentEvent {

    String from;
    String to;

    public ElementWorldChangeEvent(String from, String to) {
        super(null);
        this.from = from;
        this.to = to;
    }

}
