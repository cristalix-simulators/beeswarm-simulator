package dev.matswuuu.beeswarm.entity.slime;

import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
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
