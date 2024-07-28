package dev.matswuuu.beeswarm.event.user.mob.enemy;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

public class EnemyMobAttackUserEvent<T extends EnemyMob> extends AbstractEnemyMobEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public EnemyMobAttackUserEvent(User gamePlayer, T mob) {
        super(gamePlayer, mob);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}

