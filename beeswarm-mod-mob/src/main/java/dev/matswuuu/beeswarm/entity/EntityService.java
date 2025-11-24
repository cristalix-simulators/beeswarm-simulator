package dev.matswuuu.beeswarm.entity;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.Restorable;
import dev.matswuuu.beeswarm.event.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntityMoveEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.world.WorldService;
import dev.matswuuu.beeswarm.world.event.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityService implements Manager {

    Map<UUID, ClientEntity> entityMap = new ConcurrentHashMap<>();
    WorldService worldService;

    @NonFinal
    long last;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> {
            val current = System.currentTimeMillis();
            if (current - last >= 1) {
                if (TimeUtil.currentTimeMillis != -1) TimeUtil.currentTimeMillis++;
                last = current;
            }
        });
//        schedulerService.registerRunnable(1, () -> {
//            if (TimeUtil.currentTimeMillis != -1) TimeUtil.currentTimeMillis++;
//        });
        Enginex.getTimerManager().every(10 / 1000D, self -> tick());

        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            for (val entity : new HashSet<>(entityMap.values()))
                new EntityChangeWorldEvent<>(entity, event.getFrom(), event.getTo()).call();
        });
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            val world = entity.getLocation().getWorld();

            if (entity instanceof Restorable) {
                ((Restorable) entity).restore(event.getTo());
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
