package dev.matswuuu.beeswarm.mod.entity.mob.enemy.event;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.event.EventMob;
import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements Manager {

    @AutowiredBean
    EntityManager entityManager;
    @AutowiredBean
    BeeService beeService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EventMob) new EntityDieEvent<>(entity).call();
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_EVENT_CREATE,
                EventMob.class, mob -> new EntitySpawnEvent<>(mob).call()
        );
        modTransferManager.registerChannel(
                ModTransferChannel.TARGET_MOB_ADD,
                UUID.class, this::addTarget
        );
        modTransferManager.registerChannel(
                ModTransferChannel.TARGET_MOB_REMOVE,
                UUID.class, this::removeTarget
        );
    }

    private void addTarget(UUID uuid) {
        EnemyMob mob = entityManager.getEntity(uuid);
        if (mob != null) beeService.getTargetMobs().add(mob);
    }

    private void removeTarget(UUID uuid) {
        EnemyMob mob = entityManager.getEntity(uuid);
        if (mob != null) beeService.getTargetMobs().remove(mob);
    }

}
