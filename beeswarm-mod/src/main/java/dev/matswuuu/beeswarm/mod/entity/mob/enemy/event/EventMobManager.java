package dev.matswuuu.beeswarm.mod.entity.mob.enemy.event;

import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements Manager {

    EntityManager entityManager;
    BeeService beeService;

//    @Override
//    public void registerEvents(EventManager eventManager) {
//        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
//            val entity = event.getEntity();
//            if (entity instanceof EventMob) new EntityDieEvent<>(entity).call();
//        });
//    }
//
//    @Override
//    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel(
//                ModTransferChannel.MOB_EVENT_CREATE,
//                EventMob.class, mob -> new EntitySpawnEvent<>(mob).call()
//        );
//        modTransferManager.registerChannel(
//                ModTransferChannel.TARGET_MOB_ADD,
//                UUID.class, this::addTarget
//        );
//        modTransferManager.registerChannel(
//                ModTransferChannel.TARGET_MOB_REMOVE,
//                UUID.class, this::removeTarget
//        );
//    }
//
//    private void addTarget(UUID uuid) {
//        EnemyMob mob = entityManager.getEntity(uuid);
//        if (mob != null) beeService.getTargetMobs().add(mob);
//    }
//
//    private void removeTarget(UUID uuid) {
//        EnemyMob mob = entityManager.getEntity(uuid);
//        if (mob != null) beeService.getTargetMobs().remove(mob);
//    }

}
