package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.beeswarm.entity.WorldEntity;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import dev.matswuuu.beeswarm.entity.token.Public;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AbstractSpike extends AbstractToken implements WorldEntity<SpikeEntity>, Public {

    SpikeEntity entity;

    @Override
    public SpikeEntity createEntity(Location spawnLocation) {
        this.location = spawnLocation;
        this.entity = new SpikeEntity(location);
        return entity;
    }

    @Override
    public void spawnEntity(Location spawnLocation) {
        var craftWorld = ((CraftWorld) spawnLocation.getWorld());
        craftWorld.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }

    @Override
    public void remove() {
        entity.die();
    }

    public static abstract class AbstractSpikeBuilder<C extends AbstractSpike, B extends AbstractSpikeBuilder<C, B>>
            extends AbstractToken.AbstractTokenBuilder<C, B> {

        public AbstractSpikeBuilder() {
            name("spike");
        }

    }

}
