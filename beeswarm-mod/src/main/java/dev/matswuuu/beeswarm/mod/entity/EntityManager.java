package dev.matswuuu.beeswarm.mod.entity;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.construction.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.mod.data.entity.token.Token;
import dev.matswuuu.beeswarm.mod.event.entity.*;
import dev.matswuuu.beeswarm.mod.event.entity.collidable.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.scheduler.SchedulerService;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.impale.ImpaleSpike;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ClassUtils;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.render.EntityRender;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityManager implements Manager {

    @Getter
    Map<UUID, AbstractEntity<?, ?>> entityMap = new HashMap<>();
    @AutowiredBean
    WorldService worldService;
    @AutowiredBean
    SchedulerService schedulerService;

    @Override
    public void registerEvents(EventManager eventManager) {
        schedulerService.registerRunnable(5, this::tick);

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
        eventManager.registerEventHandler(EntityVisibilityChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Token ||
                    entity instanceof Bee ||
                    entity instanceof ImpaleSpike ||
                    entity instanceof Sprinkler) return;

            if (event.isVisible()) entity.create();
            else entity.remove();
        });
        eventManager.registerEventHandler(EntityTickEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Ticking) ((Ticking) entity).tick();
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
            val entity = entityMap.get(event.getEntity().getUniqueID());
            if (entity == null) return;

            if (entity instanceof BedrockModelEntity) {
                val bedrockModelEntity = (BedrockModelEntity) entity;
                event.setCancelled(bedrockModelEntity.getBedrockModel() != null);
            }
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.REMOVE_ENTITY,
                UUID.class, this::removeEntity
        );
    }

    private void removeEntity(UUID uuid) {
        AbstractEntity<?, ?> entity = getEntity(uuid);
        if (entity != null) new EntityDieEvent<>(entity).call();
    }

    private void tick() {
        val worldName = worldService.getWorldName();
        for (val entity : new HashSet<>(entityMap.values())) {
            val location = entity.getLocation();
            val entityWorld = location.getWorld();
            if (entityWorld != null && !worldName.equals(entityWorld)) continue;

            new EntityMoveEvent<>(entity).call();

            Enginex.getMinecraft().execute(() -> {
                new EntityTickEvent<>(entity).call();

                val far = location.isValid() && location.squaredDistance(EntityUtil.getPlayerV3()) > 512;
                    val alive = entity.isAlive();

                if (alive && far)
                    new EntityVisibilityChangeEvent<>(entity, false).call();
                else if (!alive && !far)
                    new EntityVisibilityChangeEvent<>(entity, true).call();

                if (entity instanceof Collidable) {
                    val collidableEntity = (Collidable) entity;
                    val intersectsPlayer = EntityUtil.intersectsEntity(
                            Enginex.getPlayer().getEntityBoundingBox(),
                            entity.getEntity().getEntityBoundingBox()
                    );
                    val intersected = collidableEntity.isIntersected();

                    if (!intersected && intersectsPlayer) {
                        collidableEntity.setIntersected(true);
                        new EntityCollisionChangeEvent<>(collidableEntity, true).call();
                    } else if (intersected && !intersectsPlayer) {
                        collidableEntity.setIntersected(false);
                        new EntityCollisionChangeEvent<>(collidableEntity, false).call();
                    }
                }
            });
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

    @SuppressWarnings("unchecked")
    @SafeVarargs
    public final <T extends AbstractEntity<?, ?>> List<T> getEntities(Class<T>... types) {
        val list = Arrays.asList(types);
        return (List<T>) entityMap.values().stream()
                .filter(e -> list.stream().anyMatch(c -> c.isAssignableFrom(e.getClass())))
                .collect(Collectors.toList());
    }

}
