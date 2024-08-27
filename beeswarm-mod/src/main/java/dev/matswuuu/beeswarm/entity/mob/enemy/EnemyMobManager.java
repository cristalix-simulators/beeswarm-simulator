package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.ModTransferChannel;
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

    BeeManager beeManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof EnemyMob)
                beeManager.getTargetMobs().remove(mob);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_MISS,
                int.class, this::miss
        );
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