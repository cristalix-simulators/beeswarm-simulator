package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AreaMobManager implements Manager {

    BeeManager beeManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof AreaMob)
                beeManager.getTargetMobs().add((AreaMob) mob);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof EnemyMob)
                beeManager.getTargetMobs().remove(mob);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_AREA_CREATE,
                AreaMob.class, mob -> new EntitySpawnEvent<>(mob).call());
    }

}
