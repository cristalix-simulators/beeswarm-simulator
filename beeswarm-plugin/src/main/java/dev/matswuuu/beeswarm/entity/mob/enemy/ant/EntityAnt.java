package dev.matswuuu.beeswarm.entity.mob.enemy.ant;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import org.bukkit.Location;

public abstract class EntityAnt extends EntityEnemyMob {

    protected EntityAnt(EnemyMob enemyMob, Location spawnLocation) {
        super(enemyMob, spawnLocation);
    }

}
