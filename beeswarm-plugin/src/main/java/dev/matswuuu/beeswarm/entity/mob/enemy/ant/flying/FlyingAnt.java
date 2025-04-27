package dev.matswuuu.beeswarm.entity.mob.enemy.ant.flying;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;

import java.util.UUID;

@Jacksonized
@SuperBuilder
public class FlyingAnt extends Ant {

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation, UUID playerId) {
        entity = new EntityFlyingAnt(this, spawnLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        spawnEntity(spawnLocation);
        return entity;
    }

}
