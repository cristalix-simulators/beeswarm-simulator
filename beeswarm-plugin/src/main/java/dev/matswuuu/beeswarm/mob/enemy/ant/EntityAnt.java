package dev.matswuuu.beeswarm.mob.enemy.ant;

import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import org.bukkit.Location;

public abstract class EntityAnt extends EntityEnemyMob {

    protected EntityAnt(EnemyMob enemyMob, Location spawnLocation) {
        super(enemyMob, spawnLocation);
    }

    // todo: damage player when collides with ant

}
