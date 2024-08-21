package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.element.MissText;
import dev.matswuuu.beeswarm.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.event.render.RenderTickPost;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

    @NonFinal
    List<Entity> targets;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob)
                targets.add(((EnemyMob) entity).getRenderEntity());
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EnemyMob)
                targets.remove(((EnemyMob) entity).getRenderEntity());
        });

        Enginex.registerEvent(RenderTickPost.class, event -> {
            for (val entity : entityManager.getEntityMap().values()) {
                if (!(entity instanceof EnemyMob)) continue;

                val enemyMob = (EnemyMob) entity;
                val scale = enemyMob.getScale();

                val originalEntity = enemyMob.getOriginalEntity();
                val lastX = originalEntity.getLastX();
                val lastY = originalEntity.getLastY();
                val lastZ = originalEntity.getLastZ();

                val partialTicks = Enginex.getRenderPartialTicks();
                val x = lastX + (originalEntity.getX() - lastX) * partialTicks;
                val y = lastY + (originalEntity.getY() - lastY) * partialTicks -
                        (scale == 1 ? 0.5 : scale * 0.7);
                val z = lastZ + (originalEntity.getZ() - lastZ) * partialTicks;

                val renderEntity = enemyMob.getRenderEntity();
                renderEntity.teleport(x, y, z);
                renderEntity.setYaw(originalEntity.getRotationYaw());
                renderEntity.setPitch(originalEntity.getRotationPitch());
            }
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:remove-enemy-mob", UUID.class, this::removeMob);
        modTransferManager.registerChannel("bss:miss", int.class, this::miss);
    }

    @Override
    public void initialize() {
        this.targets = beeManager.getTargetMobs();
    }

    private void removeMob(UUID uuid) {
        new EntityDieEvent<>(entityManager.getEntity(uuid)).call();
    }

    private void miss(int entityId) {
        val entity = Enginex.getWorld().getEntity(entityId);
        if (entity == null) return;

        val bb = entity.getEntityBoundingBox();
        val entityHeight = bb.getMaxY() - bb.getMinY();
        val x = entity.getX() + Math.random() * 0.6 - 0.3;
        var y = entity.getY() + entityHeight * 0.7 + entityHeight * 0.3 * Math.random();
        val z = entity.getZ() + Math.random() * 0.6 - 0.3;

        WorldPostContext.add(new MissText(x, y, z));
    }

}