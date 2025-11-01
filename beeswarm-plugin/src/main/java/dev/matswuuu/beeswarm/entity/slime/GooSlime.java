package dev.matswuuu.beeswarm.entity.slime;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.sprukkit.util.WorldUtil;
import dev.matswuuu.sprukkit.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.EntitySlime;
import org.bukkit.Location;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class GooSlime extends AbstractMob<EntityGooSlime> {

    Location midLocation;
    int size;

    @Override
    public EntityGooSlime createEntity(Location spawnLocation, UUID ownerId) {
        entity = new EntityGooSlime(this, spawnLocation, midLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

}
