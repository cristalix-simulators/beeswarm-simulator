package org.matswuuu.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.user.Stats;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerStatsChangeEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    Stats stats;
    double value;

    public PlayerStatsChangeEvent(Player who, Stats stats, double value) {
        super(who);
        this.stats = stats;
        this.value = value;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
