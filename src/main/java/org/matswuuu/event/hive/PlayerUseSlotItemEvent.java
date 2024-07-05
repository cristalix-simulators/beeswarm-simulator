package org.matswuuu.event.hive;

import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.item.AbstractItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerUseSlotItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    int index;
    AbstractItem item;
    int amount;
    AdvancedModTransfer data;

    public PlayerUseSlotItemEvent(Player player, int index, AbstractItem item,
                                  int amount, AdvancedModTransfer data) {
        super(player);
        this.index = index;
        this.item = item;
        this.amount = amount;
        this.data = data;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
