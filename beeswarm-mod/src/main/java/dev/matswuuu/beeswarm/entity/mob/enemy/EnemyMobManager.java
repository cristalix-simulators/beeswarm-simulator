package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.event.entity.*;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.event.render.RenderTickPost;
import dev.xdark.clientapi.event.render.RenderTickPre;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

    @NonFinal
    List<EnemyMob> targets;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) new EntityDieEvent<>(entity).call();
        });
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.add((EnemyMob) entity);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob) targets.remove((EnemyMob) entity);
        });

        Enginex.registerEvent(RenderTickPost.class, event -> {
            for (val entity : entityManager.getEntityMap().values()) {
                if (!(entity instanceof EnemyMob)) continue;

                val enemyMob = (EnemyMob) entity;
                val originalEntity = enemyMob.getOriginalEntity();
                val lastX = originalEntity.getLastX();
                val lastY = originalEntity.getLastY();
                val lastZ = originalEntity.getLastZ();
                val partialTicks = Enginex.getRenderPartialTicks();

                val x = lastX + (originalEntity.getX() - lastX) * partialTicks;
                val y = lastY + (originalEntity.getY() - lastY) * partialTicks;
                val z = lastZ + (originalEntity.getZ() - lastZ) * partialTicks;

                val renderEntity = enemyMob.getRenderEntity();
                renderEntity.teleport(x, y - 0.5, z);
                renderEntity.setYaw(originalEntity.getRotationYaw());
                renderEntity.setPitch(originalEntity.getRotationPitch());
            }
        });
    }

    @Override
    public void initialize() {
        this.targets = beeManager.getTargetMobs();
    }

}