package org.matswuuu.events.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.shopitem.ShopItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerEquipShopItemEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    ShopItem item;

    public PlayerEquipShopItemEvent(Player who, ShopItem item) {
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