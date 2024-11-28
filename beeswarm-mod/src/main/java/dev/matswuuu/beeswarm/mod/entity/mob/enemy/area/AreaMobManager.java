package dev.matswuuu.beeswarm.mod.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.area.AreaMob;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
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

    @AutowiredBean
    BeeService beeService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof AreaMob)
                beeService.getTargetMobs().add((AreaMob) mob);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_AREA_CREATE,
                AreaMob.class, mob -> new EntitySpawnEvent<>(mob).call()
        );
    }

}
