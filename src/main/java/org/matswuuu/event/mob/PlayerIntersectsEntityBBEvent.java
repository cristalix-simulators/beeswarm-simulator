package org.matswuuu.event.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerIntersectsEntityBBEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    UUID mobUuid;
    boolean intersects;

    public PlayerIntersectsEntityBBEvent(Player who, UUID mobUuid, boolean intersects) {
        super(who);
        this.mobUuid = mobUuid;
        this.intersects = intersects;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
