package org.matswuuu.entity;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.WorldsManager;
import org.matswuuu.amulet.AmuletManager;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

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

        worldsManager.onWorldChange(this::changeWorld);
    }

    public void spawnEntity(AbstractEntity abstractEntity) {
        val world = worldsManager.getWorld();

        world.spawnEntity(abstractEntity.getEntity());

        entities.add(abstractEntity);
    }

    public void removeEntity(AbstractEntity abstractEntity) {
        val world = worldsManager.getWorld();

        world.removeEntity(abstractEntity.getEntity());
        entities.remove(abstractEntity);
    }

    private void changeWorld(World previousWorld, World currentWorld) {
        for (val entity : entities) {
            val e = entity.getEntity();

            previousWorld.removeEntity(e);
            currentWorld.spawnEntity(e);
        }
    }
}
