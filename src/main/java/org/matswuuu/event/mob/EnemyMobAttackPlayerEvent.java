package org.matswuuu.event.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.mob.enemymob.EnemyMob;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobAttackPlayerEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    EnemyMob mob;

    public EnemyMobAttackPlayerEvent(Player who, EnemyMob mob) {
        super(who);
        this.mob = mob;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}

