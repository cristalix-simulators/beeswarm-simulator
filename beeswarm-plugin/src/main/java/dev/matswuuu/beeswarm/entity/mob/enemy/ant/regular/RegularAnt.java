package dev.matswuuu.beeswarm.entity.mob.enemy.ant.regular;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

import java.util.UUID;

@Jacksonized
@SuperBuilder
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegularAnt extends Ant implements CollidableAnt {

    @JsonIgnore
    Location midLocation;

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation, UUID playerId) {
        entity = new EntityRegularAnt(this, spawnLocation, midLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        spawnEntity(spawnLocation);
        return entity;
    }

}
