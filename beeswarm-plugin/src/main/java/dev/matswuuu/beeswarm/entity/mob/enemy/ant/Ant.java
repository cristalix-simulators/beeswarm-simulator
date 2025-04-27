package dev.matswuuu.beeswarm.entity.mob.enemy.ant;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.BedrockEnemyEntity;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;

import java.util.UUID;

@SuperBuilder
public abstract class Ant extends BedrockEnemyEntity {

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation, UUID playerId) {
        entity = new EntityAnt(this, spawnLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        spawnEntity(spawnLocation);
        return entity;
    }

}
