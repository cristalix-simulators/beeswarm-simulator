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
    WorldsManager worldsManager;

    public EntityManager(WorldsManager worldsManager) {
        this.worldsManager = worldsManager;

        new CloudManager(this);
        new FireflyManager(this);
        new RogueViciousBeeManager(worldsManager, this);
        new AmuletManager(this);

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val e : new HashSet<>(entities.values())) {
                e.entityMoves();

                val entityWorld = e.getWorld();
                if ((entityWorld == null) || worldsManager.getWorldName().equals(entityWorld)) {
                    val playerV3 = EntityUtil.getEntityV3(Enginex.getPlayer());
                    val far = e.getEntityV3().squaredDistance(playerV3) > 512;
                    val alive = e.isAlive();
                    if (alive && far)
                        e.visibilityStateChanges(false);
                    else if (!alive && !far)
                        e.visibilityStateChanges(true);

                    val intersectsPlayer = e.intersectsPlayer();
                    val wasIntersected = e.isWasIntersected();
                    if (!wasIntersected && intersectsPlayer)
                        e.collisionStateChanges(true);
                    else if (wasIntersected && !intersectsPlayer)
                        e.collisionStateChanges(false);
                }
            }
        }, 0, 5, TimeUnit.MILLISECONDS);

        worldsManager.onWorldChanges((previousWorldName, currentWorldName) -> {
            for (val e : new HashSet<>(entities.values()))
                e.worldChanges(previousWorldName, currentWorldName);
        });
    }

    public void addEntity(AbstractEntity entity) {
        entities.put(entity.getUuid(), entity);
        entity.createEntity();

        val entityWorld = entity.getWorld();
        if ((entityWorld != null) &&  !worldsManager.getWorldName().equals(entityWorld))
            entity.removeEntity();
    }

    public void removeEntity(AbstractEntity entity) {
        entities.remove(entity.getUuid());
        entity.removeEntity();
    }

    public AbstractEntity getEntity(UUID uuid) {
        return entities.get(uuid);
    }
}
