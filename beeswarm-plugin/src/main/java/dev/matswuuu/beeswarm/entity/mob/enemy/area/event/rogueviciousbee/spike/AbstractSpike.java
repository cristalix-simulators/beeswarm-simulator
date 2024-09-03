package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.beeswarm.entity.WorldEntity;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import dev.matswuuu.beeswarm.entity.token.EntityPublicToken;
import dev.matswuuu.beeswarm.entity.token.Public;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AbstractSpike extends AbstractToken implements WorldEntity<SpikeEntity>, Public {

    SpikeEntity entity;

    protected AbstractSpike(long expireAfter, TimeUnit unit) {
        super("spike", expireAfter, unit);
    }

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

}
