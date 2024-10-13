package dev.matswuuu.beeswarm.event.user.guide;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerStartNextGuideStageEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    int index;

    public PlayerStartNextGuideStageEvent(Player who, int index) {
        super(who);
        this.index = index;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
