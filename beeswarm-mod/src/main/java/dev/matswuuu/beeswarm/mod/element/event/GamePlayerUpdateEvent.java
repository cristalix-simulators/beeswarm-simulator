package dev.matswuuu.beeswarm.mod.element.event;

import dev.matswuuu.beeswarm.mod.player.data.BeeSwarmGamePlayer;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.ComponentEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerUpdateEvent extends ComponentEvent {

    BeeSwarmGamePlayer gamePlayer;

    public GamePlayerUpdateEvent(BeeSwarmGamePlayer gamePlayer) {
        super(null);
        this.gamePlayer = gamePlayer;
    }

}
