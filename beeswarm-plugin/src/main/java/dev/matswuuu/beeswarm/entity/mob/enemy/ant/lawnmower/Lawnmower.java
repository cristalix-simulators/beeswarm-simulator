package dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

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
    public LawnmowerEntity createEntity(Location spawnLocation, UUID playerId) {
        entity = new LawnmowerEntity(this, spawnLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        spawnEntity(spawnLocation);
        return entity;
    }

    public ItemStack getTexture() {
        return Utils.getTexturedItemStack("lawnmower");
    }

    public boolean isArrived() {
        return entity != null && MCUtil.toLocation(entity).distanceSquared(targetLocation) < 10;
    }

}
