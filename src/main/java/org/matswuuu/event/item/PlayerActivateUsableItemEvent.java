package org.matswuuu.event.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.item.craftable.usable.UsableItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerActivateUsableItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    UsableItem item;

    public PlayerActivateUsableItemEvent(Player who, UsableItem item) {
        super(who);
        this.item = item;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}