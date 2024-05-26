package org.matswuuu.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityManager implements InitializableManager {

    Map<UUID, AbstractEntity> entities = new HashMap<>();
    WorldsManager worldsManager;

    @Override
    public void initialize() {
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val worldName = worldsManager.getWorldName();
            for (val e : new HashSet<>(entities.values())) {
                val entityWorld = e.getWorld();
                if ((entityWorld != null) && !worldName.equals(entityWorld)) continue;

                e.entityMove();

                val far = e.getEntityV3().squaredDistance(V3.playerPos) > 512;
                val alive = e.isAlive();
                if (alive && far) e.visibilityStateChange(false);
                else if (!alive && !far) e.visibilityStateChange(true);

                val intersectsPlayer = e.intersectsPlayer();
                val wasIntersected = e.isWasIntersected();
                if (!wasIntersected && intersectsPlayer) e.collisionStateChange(true);
                else if (wasIntersected && !intersectsPlayer) e.collisionStateChange(false);
            }
        }, 0, 5, TimeUnit.MILLISECONDS);

        worldsManager.onWorldChanges((previousWorldName, currentWorldName) -> {
            for (val e : new HashSet<>(entities.values()))
                e.worldChange(previousWorldName, currentWorldName);
        });
    }

    public void addEntity(AbstractEntity entity) {
        entities.put(entity.getUuid(), entity);
        entity.createEntity();

        val entityWorld = entity.getWorld();
        if ((entityWorld != null) && !worldsManager.getWorldName().equals(entityWorld))
            entity.removeEntity();
    }

    public void removeEntity(AbstractEntity entity) {
        entities.remove(entity.getUuid());
        entity.removeEntity();
    }

    public AbstractEntity getEntity(UUID uuid) {
        return entities.get(uuid);
    }

    @SafeVarargs
    public final List<AbstractEntity> getEntities(Class<? extends AbstractEntity>... clazzes) {
        val list = Arrays.asList(clazzes);
        return entities.values().stream()
                .filter(e -> list.contains(e.getClass()))
                .collect(Collectors.toList());
    }

}
