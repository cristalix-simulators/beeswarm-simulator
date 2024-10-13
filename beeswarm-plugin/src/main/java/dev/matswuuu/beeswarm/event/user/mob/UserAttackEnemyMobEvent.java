package dev.matswuuu.beeswarm.event.user.mob;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserAttackEnemyMobEvent<T extends EnemyMob> extends AbstractMobEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    int damage;

    public UserAttackEnemyMobEvent(User gamePlayer, T mob, int damage) {
        super(gamePlayer, mob);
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
