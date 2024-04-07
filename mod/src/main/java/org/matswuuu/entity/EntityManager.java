package org.matswuuu.entity;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.cloud.CloudManager;
import org.matswuuu.entity.publicmob.firefly.FireflyManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityManager {
    Set<AbstractEntity> entities = new HashSet<>();

    public EntityManager(WorldsManager worldsManager) {
        new CloudManager(this);
        new FireflyManager(worldsManager, this);

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val e : entities)
                for (val consumer : e.getEntityMoveConsumers())
                    consumer.accept(e);
        }, 0, 5, TimeUnit.MILLISECONDS);
    }

    public void addEntity(AbstractEntity entity) {
        entities.add(entity);
    }
    public void removeEntity(AbstractEntity entity) {
        entities.add(entity);
        entity.remove();
    }
}
