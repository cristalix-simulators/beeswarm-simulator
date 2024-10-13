package dev.matswuuu.beeswarm.event.user.mob.enemy;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobSpawnEvent<T extends EnemyMob> extends AbstractEnemyMobEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    Location location;

    public EnemyMobSpawnEvent(User gamePlayer, T mob, Location location) {
        super(gamePlayer, mob);
        this.location = location;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
