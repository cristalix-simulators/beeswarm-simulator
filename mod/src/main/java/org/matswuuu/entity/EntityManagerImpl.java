package org.matswuuu.entity;

import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.amulet.AmuletManager;
import ru.cristalix.enginex.Enginex;

import java.util.HashSet;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityManagerImpl {
    final Set<AbstractEntity> entities = new HashSet<>();
    final WorldsManager worldsManager;

    public EntityManagerImpl(WorldsManager worldsManager) {
        this.worldsManager = worldsManager;

        new AmuletManager(this);
    }

    public void spawnEntity(AbstractEntity abstractEntity) {
        val world = Enginex.getWorld();

        entities.add(abstractEntity);
        world.spawnEntity(abstractEntity.getEntity());
    }

    public void removeEntity(AbstractEntity abstractEntity) {
        val world = Enginex.getWorld();

        entities.remove(abstractEntity);
        world.removeEntity(abstractEntity.getEntity());
    }
}
