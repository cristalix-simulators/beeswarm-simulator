package org.matswuuu.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectPollenEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    double pollen;

    public PlayerCollectPollenEvent(Player who, double pollen) {
        super(who);
        this.pollen = pollen;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
