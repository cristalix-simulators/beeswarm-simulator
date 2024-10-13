package dev.matswuuu.beeswarm.event.user.mob.enemy;

import dev.matswuuu.beeswarm.event.user.mob.AbstractMobEvent;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;

public abstract class AbstractEnemyMobEvent<T extends EnemyMob> extends AbstractMobEvent<T> {

    public AbstractEnemyMobEvent(User gamePlayer, T mob) {
        super(gamePlayer, mob);
    }

}
