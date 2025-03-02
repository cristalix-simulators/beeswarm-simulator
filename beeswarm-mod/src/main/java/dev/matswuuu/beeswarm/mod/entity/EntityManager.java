package dev.matswuuu.beeswarm.mod.entity;

import dev.matswuuu.beeswarm.mod.event.entity.*;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.scheduler.SchedulerService;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;

import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityManager implements Manager {

    @Getter
    Map<UUID, AbstractEntity<?, ?>> entityMap = new HashMap<>();
    WorldService worldService;
    SchedulerService schedulerService;

    @Getter
    @NonFinal
    SchedulerService.Loop loop;

    @Override
    public void registerEvents(EventManager eventManager) {
        schedulerService.registerRunnable(1, () -> {
            if (TimeUtil.currentTimeMillis != -1) TimeUtil.currentTimeMillis++;
        });
        loop = schedulerService.registerRunnable(10, this::tick);

        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            for (val entity : new HashSet<>(entityMap.values()))
                new EntityChangeWorldEvent<>(entity, event.getFrom(), event.getTo()).call();
        });
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            val world = entity.getLocation().getWorld();
            if (world != null && !event.getTo().equals(world)) entity.remove();
            else entity.create();
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event ->
                addEntity(event.getEntity()));
        eventManager.registerEventHandler(EntityDieEvent.class, event ->
                removeEntity(event.getEntity()));
    }

    private void tick() {
        val worldName = worldService.getWorldName();
        val entities = new HashSet<>(entityMap.values());
        for (val entity : entities) {
            val entityWorld = entity.getLocation().getWorld();
            if (entityWorld != null && !worldName.equals(entityWorld)) continue;

            new EntityMoveEvent<>(entity).call();
        }
    }

    public void addEntity(AbstractEntity<?, ?> entity) {
        entityMap.put(entity.getUuid(), entity);
        entity.create();

        val entityWorld = entity.getLocation().getWorld();
        if (entityWorld != null && !worldService.getWorldName().equals(entityWorld))
            entity.remove();
    }

    public void removeEntity(AbstractEntity<?, ?> entity) {
        entityMap.remove(entity.getUuid());
        entity.remove();
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractEntity<T, ?>> T getEntity(UUID uuid) {
        return (T) entityMap.get(uuid);
    }

}
