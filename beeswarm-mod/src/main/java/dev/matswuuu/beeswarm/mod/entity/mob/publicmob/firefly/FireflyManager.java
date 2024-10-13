package dev.matswuuu.beeswarm.mod.entity.mob.publicmob.firefly;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FireflyManager implements Manager {
    
    List<Firefly> fireflies = new ArrayList<>();

    // todo: rewrite
//    @Override
//    public void registerEvents(EventManager eventManager) {
//        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
//            val entity = event.getEntity();
//            if (!(entity instanceof Firefly)) return;
//            val firefly = (Firefly) entity;
//
//            if (firefly.getTargets().size() < 3 && !firefly.isDay())
//                ModTransferManager.get().send("bss:bb_intersects", firefly.getUuid(), event.isIntersects());
//        });
//    }
//
//    @Override
//    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel("bss:spawn_fireflies", this::spawnFireflies);
//        modTransferManager.registerChannel("bss:move_firefly", this::moveFirefly);
//        modTransferManager.registerChannel("bss:remove_fireflies", data -> removeFireflies());
//    }
//
//    private void spawnFireflies(AdvancedModTransfer data) {
//        val world = data.readString();
//        val texture = data.readItem();
//
//        while (data.isReadable()) {
//            val uuid = data.readUUID();
//            val x = data.readInt();
//            val y = data.readInt() + 0.5;
//            val z = data.readInt();
//
//            val firefly = new Firefly(uuid, world, texture);
//            firefly.onEntityDie(entityManager::removeEntity);
//            firefly.getTargets().add(new V3(x, y, z));
//
//            fireflies.put(uuid, firefly);
//            entityManager.addEntity(firefly);
//
//        }
//    }
//
//    private void moveFirefly(AdvancedModTransfer data) {
//        val uuid = data.readUUID();
//        val firefly = fireflies.get(uuid);
//
//        while (data.isReadable()) {
//            val x = data.readInt();
//            val y = data.readInt() + 0.5;
//            val z = data.readInt();
//
//            firefly.getTargets().add(new V3(x, y, z));
//        }
//    }
//
//    private void removeFireflies() {
//        for (val firefly : fireflies) {
//            firefly.setDay(true);
//
//            val targets = firefly.getTargets();
//            targets.clear();
//            targets.add(new V3(0, 150, 0));
//        }
//
//        fireflies.clear();
//    }

}
