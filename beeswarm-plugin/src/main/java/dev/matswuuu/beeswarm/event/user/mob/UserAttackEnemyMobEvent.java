package dev.matswuuu.beeswarm.event.user.mob;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserAttackEnemyMobEvent extends GamePlayerEvent<User> {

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
