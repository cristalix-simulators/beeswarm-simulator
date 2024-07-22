package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.event.entity.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.event.EventManager;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

    @NonFinal
    List<EnemyMob<?>> targets;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) new EntityDieEvent(entity).call();
        });
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob && event.isIntersects())
                ModTransferManager.get().send("bss:mob-attack", entity.getUuid());
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.add((EnemyMob<?>) entity);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.remove((EnemyMob<?>) entity);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:upd_mob_health", this::updateMobHealth);
        modTransferManager.registerChannel("bss:remove_mob", UUID.class, this::entityDie);
    }

    @Override
    public void initialize() {
        this.targets = beeManager.getTargetMobs();
    }

// todo: rewrite
//    public void removeEntity(EnemyMob mob) {
//        new AdvancedModTransfer()
//                .writeUUID(mob.getUuid())
//                .send("bss:rem_target_mob"); // ???
//    }

    private void updateMobHealth(AdvancedByteBuf data) {
        val uuid = data.readUUID();
        val mob = (EnemyMob<?>) entityManager.getEntity(uuid);

        if (mob != null) {
            val health = data.readInt();
            mob.setHealth(health);
            if (health <= 0) new EntityDieEvent(mob).call();
        }
    }

    private void entityDie(UUID uuid) {
        val mob = (EnemyMob<?>) entityManager.getEntity(uuid);
        if (mob != null) new EntityDieEvent(mob).call();
    }

}