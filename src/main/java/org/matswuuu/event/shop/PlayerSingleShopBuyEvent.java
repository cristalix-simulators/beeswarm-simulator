package org.matswuuu.event.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerSingleShopBuyEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String name;

    public PlayerSingleShopBuyEvent(Player who, String name) {
        super(who);
        this.name = name;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
