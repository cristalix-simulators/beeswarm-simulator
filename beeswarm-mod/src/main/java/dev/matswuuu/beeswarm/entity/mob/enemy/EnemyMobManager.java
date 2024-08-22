package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.element.MissText;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.RenderTickPost;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;

import java.util.Objects;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    EntityManager entityManager;
    BeeManager beeManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof EnemyMob)
                beeManager.getTargetMobs().remove(mob);
        });

        Enginex.registerEvent(RenderTickPost.class, event -> {
            for (val mob : entityManager.getEntityMap().values()) {
                if (!(mob instanceof EnemyMob)) continue;

                val enemyMob = (EnemyMob) mob;
                val originalEntity = enemyMob.getOriginalEntity();
                val lastX = originalEntity.getLastX();
                val lastY = originalEntity.getLastY();
                val lastZ = originalEntity.getLastZ();

                val scale = enemyMob.getScale();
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

    private void removeMob(UUID uuid) {
        AbstractEntity<?, ?> mob = entityManager.getEntity(uuid);
        if (mob != null) new EntityDieEvent<>(mob).call();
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