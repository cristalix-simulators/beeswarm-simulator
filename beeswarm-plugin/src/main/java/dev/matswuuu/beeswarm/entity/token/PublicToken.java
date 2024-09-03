package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.entity.WorldEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class PublicToken<T extends EntityPublicToken> extends AbstractToken implements WorldEntity<T>, Public {

    T entity;

    public PublicToken(String name, long expireAfter, TimeUnit unit) {
        super(name, expireAfter, unit);
    }

    @SuppressWarnings("unchecked")
    @Override
    public T createEntity(Location spawnLocation) {
        this.location = spawnLocation;
        this.entity = (T) new EntityPublicToken(location, itemTexture);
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
