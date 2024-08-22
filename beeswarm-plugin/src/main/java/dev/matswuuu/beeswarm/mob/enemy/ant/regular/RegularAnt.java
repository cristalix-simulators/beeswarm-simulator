package dev.matswuuu.beeswarm.mob.enemy.ant.regular;

import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.ant.Ant;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

@Jacksonized
@SuperBuilder
public class RegularAnt extends Ant {

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityRegularAnt(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

}
