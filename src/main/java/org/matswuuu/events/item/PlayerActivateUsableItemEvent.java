package org.matswuuu.events.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.User;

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

    public HandlerList getHandlers() {
        return handlers;
    }
}