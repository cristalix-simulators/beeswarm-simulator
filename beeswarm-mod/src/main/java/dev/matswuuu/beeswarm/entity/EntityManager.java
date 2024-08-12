package dev.matswuuu.beeswarm.entity;

import dev.matswuuu.beeswarm.entity.token.Token;
import dev.matswuuu.beeswarm.event.entity.*;
import dev.matswuuu.beeswarm.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.gameloop.PeriodicalGameLoop;
import dev.matswuuu.beeswarm.structure.WorldManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityManager implements Manager {

    Map<UUID, AbstractEntity<?, ?>> entityMap = new HashMap<>();
    WorldManager worldManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        PeriodicalGameLoop.onTick(5, this::onTick);

        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            for (val entity : new HashSet<>(entityMap.values()))
                new EntityChangeWorldEvent(entity, event.getFrom(), event.getTo()).call();
        });
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            val world = entity.getWorld();
            if (world != null && !event.getTo().equals(world)) entity.remove();
            else if (event.getTo().equals(world)) entity.create();
            else entity.create();
        });
        eventManager.registerEventHandler(EntityVisibilityChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Token) return;

            if (event.isVisible()) entity.create();
            else entity.remove();
        });
        eventManager.registerEventHandler(EntityMoveEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Moving) ((Moving) entity).move();
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event ->
                addEntity(event.getEntity()));
        eventManager.registerEventHandler(EntityDieEvent.class, event ->
                removeEntity(event.getEntity()));

        Enginex.registerEvent(EntityRender.class, event -> {
            val uuid = event.getEntity().getUniqueID();
            event.setCancelled(entityMap.containsKey(uuid) &&
                    entityMap.get(uuid).getModel() != null);
        });
    }

    @Override
    public void disable() {
        for (val entity : new HashSet<>(entityMap.values()))
            new EntityDieEvent(entity).call();
    }

    private void onTick() {
        val worldName = worldManager.getWorldName();
        for (val entity : new HashSet<>(entityMap.values())) {
            val location = entity.getLocation();
            val entityWorld = location.getWorld();
            if (entityWorld != null && !worldName.equals(entityWorld)) continue;

            new EntityMoveEvent(entity).call();

            val far = location.squaredDistance(EntityUtil.getPlayerV3()) > 512;
            val alive = entity.isAlive();
            if (alive && far)
                new EntityVisibilityChangeEvent(entity, false).call();
            else if (!alive && !far)
                new EntityVisibilityChangeEvent(entity, true).call();

            val intersectsPlayer = EntityUtil.intersectsPlayer(entity);
            val wasIntersected = entity.isWasIntersected();
            if (!wasIntersected && intersectsPlayer) {
                entity.setWasIntersected(true);
                new EntityCollisionChangeEvent(entity, true).call();
            } else if (wasIntersected && !intersectsPlayer) {
                entity.setWasIntersected(false);
                new EntityCollisionChangeEvent(entity, false).call();
            }
        }
    }

    public void addEntity(AbstractEntity<?, ?> entity) {
        entityMap.put(entity.getUuid(), entity);
        entity.create();

        val entityWorld = entity.getLocation().getWorld();
        if ((entityWorld != null) && !worldManager.getWorldName().equals(entityWorld))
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

    @SuppressWarnings("unchecked")
    @SafeVarargs
    public final <T extends AbstractEntity<?, ?>> List<T> getEntities(Class<T>... types) {
        val list = Arrays.asList(types);
        return (List<T>) entityMap.values().stream()
                .filter(e -> list.contains(e.getClass()))
                .collect(Collectors.toList());
    }

}
