package org.matswuuu.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.amulet.AmuletManager;
import org.matswuuu.entity.cloud.CloudManager;
import org.matswuuu.entity.mob.enemy.event.rogueviciousbee.RogueViciousBeeManager;
import org.matswuuu.entity.mob.publicmob.firefly.FireflyManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityManager {
    Map<UUID, AbstractEntity> entities = new HashMap<>();

    public EntityManager(WorldsManager worldsManager) {
        new CloudManager(this);
        new FireflyManager(worldsManager, this);
        new RogueViciousBeeManager(this, worldsManager);
        new AmuletManager(this);

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val e : new HashSet<>(entities.values())) {
                for (val consumer : e.getEntityMovesConsumers())
                    consumer.accept(e);

                val intersectsPlayer = e.intersectsPlayer();
                if (!e.isWasIntersected() && intersectsPlayer) {
                    e.setWasIntersected(true);

                    for (val consumer : e.getOnCollisionChangesConsumers())
                        consumer.accept(e, true);
                } else if (e.isWasIntersected() && !intersectsPlayer) {
                    e.setWasIntersected(false);

                    for (val consumer : e.getOnCollisionChangesConsumers())
                        consumer.accept(e, false);
                }
            }
        }, 0, 5, TimeUnit.MILLISECONDS);

        worldsManager.onWorldChangesByName((previousWorldName, currentWorldName) -> {
            for (val e : entities.values())
                for (val consumer : e.getOnWorldChangeConsumers())
                    consumer.accept(e, previousWorldName, currentWorldName);
        });
    }

    public void addEntity(AbstractEntity entity) {
        entities.put(entity.getUuid(), entity);
    }

    public void removeEntity(AbstractEntity entity) {
        entities.remove(entity.getUuid());
        entity.remove();
    }

    public AbstractEntity getEntity(UUID uuid) {
        return entities.get(uuid);
    }
}
