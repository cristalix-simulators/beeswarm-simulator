package org.matswuuu.event.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RepeatableUsableItemActivatesEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    RepeatableUsableItem item;

    public RepeatableUsableItemActivatesEvent(Player who, RepeatableUsableItem item) {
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