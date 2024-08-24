package dev.matswuuu.beeswarm.mob.enemy.ant.lawnmower;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Lawnmower extends AbstractMob<LawnmowerEntity> implements CollidableAnt {

    int damage;
    double spawnTime;
    Location spawnLocation;
    Location targetLocation;

    @Override
    public LawnmowerEntity createEntity(Location spawnLocation) {
        entity = new LawnmowerEntity(this, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

    public ItemStack getTexture() {
        return Utils.getProfileSkull("enemy/" + getName());
    }

    public boolean isArrived() {
        return entity != null && MCUtil.toLocation(entity).distanceSquared(targetLocation) < 10;
    }

}
