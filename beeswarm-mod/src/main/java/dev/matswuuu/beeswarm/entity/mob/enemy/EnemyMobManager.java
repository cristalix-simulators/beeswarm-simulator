package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.event.entity.*;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

    @NonFinal
    List<EnemyMob<?>> targets;

    @SuppressWarnings("rawtypes")
    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) new EntityDieEvent(entity).call();
        });
        eventManager.registerEventHandler(EntityMoveEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) attackPlayer((EnemyMob) entity);
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.add((EnemyMob) entity);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.remove((EnemyMob) entity);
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

    private void attackPlayer(EnemyMob<?> mob) {
        val current = System.currentTimeMillis();
        if (EntityUtil.intersectsPlayer(mob) && mob.getNextAttack() < current) {
            mob.setNextAttack(current + 1_000);
            ModTransferManager.get().send("bss:mob-attack", mob.getUuid());
        }
    }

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