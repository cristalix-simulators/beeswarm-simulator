package org.matswuuu.events.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.token.AbstractToken;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectTokenEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    UUID ownerUuid;
    AbstractToken token;
    FlowerBlock fb;

    public PlayerCollectTokenEvent(Player who, UUID ownerUuid, AbstractToken token, FlowerBlock fb) {
        super(who);
        this.ownerUuid = ownerUuid;
        this.token = token;
        this.fb = fb;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}
