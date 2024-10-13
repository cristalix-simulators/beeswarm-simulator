package dev.matswuuu.beeswarm.entity.mob.enemy.ant.flying;

import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

@Jacksonized
@SuperBuilder
public class FlyingAnt extends Ant {

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityFlyingAnt(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

}
