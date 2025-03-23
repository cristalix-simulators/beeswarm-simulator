package dev.matswuuu.beeswarm.entity.mob.enemy.ant;

import dev.matswuuu.beeswarm.entity.mob.enemy.BedrockEnemyEntity;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;

@SuperBuilder
public abstract class Ant extends BedrockEnemyEntity {

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityAnt(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

}
