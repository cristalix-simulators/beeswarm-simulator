package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.element.HealthBar;
import dev.matswuuu.beeswarm.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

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
        val mob = (EnemyMob) entityManager.getEntity(uuid);
        if (mob != null) beeManager.getTargetMobs().add(mob);
    }

    private void removeTarget(UUID uuid) {
        val mob = (EnemyMob) entityManager.getEntity(uuid);
        if (mob != null) beeManager.getTargetMobs().remove(mob);
    }

}
