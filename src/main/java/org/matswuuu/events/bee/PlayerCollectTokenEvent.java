package org.matswuuu.events.bee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.abilities.AbstractAbility;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectTokenEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    AbstractAbility ability;
    Bee bee;
    FlowerBlock flowerBlock;

    public PlayerCollectTokenEvent(Player who, AbstractAbility ability, Bee bee, FlowerBlock flowerBlock) {
        super(who);
        this.ability = ability;
        this.bee = bee;
        this.flowerBlock = flowerBlock;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}