package org.matswuuu.events.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.mob.enemymob.EnemyMob;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobAttackPlayerEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    EnemyMob mob;
    UUID mobUuid;

    public EnemyMobAttackPlayerEvent(Player who, EnemyMob mob, UUID mobUuid) {
        super(who);
        this.mob = mob;
        this.mobUuid = mobUuid;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}

