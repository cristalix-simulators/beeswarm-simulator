package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class EventMob extends EnemyMob {

    @Override
    public void remove() {
        super.remove();
        originalEntity.setInvisible(false);
    }

}
