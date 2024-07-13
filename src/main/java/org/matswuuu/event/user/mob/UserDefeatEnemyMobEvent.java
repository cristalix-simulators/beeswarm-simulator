package org.matswuuu.event.user.mob;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserDefeatEnemyMobEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    EnemyMob mob;

    public UserDefeatEnemyMobEvent(User user, EnemyMob mob) {
        super(user);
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

