package dev.matswuuu.beeswarm.event.user.mob.enemy;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobSpawnEvent<T extends EnemyMob> extends AbstractEnemyMobEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    int x;
    int y;
    int z;

    public EnemyMobSpawnEvent(User gamePlayer, T mob, int x, int y, int z) {
        super(gamePlayer, mob);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
