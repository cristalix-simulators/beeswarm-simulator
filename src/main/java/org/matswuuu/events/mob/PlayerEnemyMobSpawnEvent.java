package org.matswuuu.events.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerEnemyMobSpawnEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    EnemyMob mob;
    int x;
    int y;
    int z;

    public PlayerEnemyMobSpawnEvent(Player who, EnemyMob mob, int x, int y, int z) {
        super(who);
        this.mob = mob;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}
