package dev.matswuuu.beeswarm.entity.mob.enemy.ant.regular;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

@Jacksonized
@SuperBuilder
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegularAnt extends Ant implements CollidableAnt {

    @JsonIgnore
    Location midLocation;

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation) {
        entity = new EntityRegularAnt(this, spawnLocation, midLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

}
