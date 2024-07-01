package org.matswuuu.event.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserAttackEnemyMobEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    EnemyMob mob;
    int damage;

    public UserAttackEnemyMobEvent(User user, EnemyMob mob, int damage) {
        super(user);
        this.mob = mob;
        this.damage = damage;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
