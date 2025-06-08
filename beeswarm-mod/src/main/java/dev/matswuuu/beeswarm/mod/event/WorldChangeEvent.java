package dev.matswuuu.beeswarm.mod.event;

import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.ComponentEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldChangeEvent extends ComponentEvent {

    String from;
    String to;

    public WorldChangeEvent(String from, String to) {
        super(null);
        this.from = from;
        this.to = to;
    }

}
