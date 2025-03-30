package dev.matswuuu.beeswarm.mod.service.entity;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.data.entity.Restorable;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.scheduler.SchedulerService;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityService implements Manager {

    Map<UUID, ClientEntity> entityMap = new ConcurrentHashMap<>();
    SchedulerService schedulerService;
    WorldService worldService;

    @Override
    public void registerEvents(EventManager eventManager) {
        schedulerService.registerRunnable(1, () -> {
            if (TimeUtil.currentTimeMillis != -1) TimeUtil.currentTimeMillis++;
        });
        schedulerService.registerRunnable(10, this::tick);

        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            for (val entity : new HashSet<>(entityMap.values()))
                new EntityChangeWorldEvent<>(entity, event.getFrom(), event.getTo()).call();
        });
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            val world = entity.getLocation().getWorld();

            if (entity instanceof Restorable) {
                ((Restorable) entity).restore();
            } else if (!event.getTo().equals(world)) {
                removeEntity(entity);
            }
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event ->
                addEntity(event.getEntity()));
        eventManager.registerEventHandler(EntityDieEvent.class, event ->
                removeEntity(event.getEntity().getEntityId()));

        Enginex.registerEvent(EntityDespawn.class, event -> {
            val entity = event.getEntity();
            val beeswarm = entity.getCustomNbt().getBoolean(NBTKey.BEESWARM_ENTITY);
            val entityId = entity.getUniqueID();
            if (beeswarm) removeEntity(entityId);
        });
    }

    private void tick() {
        val worldName = worldService.getWorldName();
        val entities = new HashSet<>(entityMap.values());
        for (val entity : entities) {
            val entityWorld = entity.getLocation().getWorld();
            if (entityWorld == null || worldName.equals(entityWorld)) {
                new EntityMoveEvent<>(entity).call();
            }
        }
    }

    public ClientEntity getEntity(UUID entityId) {
        return entityMap.get(entityId);
    }

    public void addEntity(ClientEntity entity) {
        if (entity instanceof AbstractEntity<?, ?>) {
            ((AbstractEntity<?, ?>) entity).create();
        }

        val entityWorld = entity.getLocation().getWorld();
        if (entityWorld != null && !worldService.getWorldName().equals(entityWorld))
            entity.remove();

        val oldEntity = entityMap.put(entity.getEntityId(), entity);
        if (oldEntity != null && !oldEntity.equals(entity)) {
            removeEntity(oldEntity);
        }
    }

    public void removeEntity(UUID entityId) {
        val entity = entityMap.remove(entityId);
        if (entity != null) removeEntity(entity);
    }

    public void removeEntity(ClientEntity entity) {
        entity.remove();
        new EntityDieEvent<>(entity).call();
    }

}
