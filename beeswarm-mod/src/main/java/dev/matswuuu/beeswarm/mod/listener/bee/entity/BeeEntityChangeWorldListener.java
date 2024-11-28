package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeEntityChangeWorldListener implements EventListener<EntityChangeWorldEvent> {

    @AutowiredBean
    BeeService beeService;

    @Override
    public Class<EntityChangeWorldEvent> getEventClass() {
        return EntityChangeWorldEvent.class;
    }

    @Override
    public void onEvent(EntityChangeWorldEvent event) {
        val entity = event.getEntity();
        if (!(entity instanceof Bee)) return;

        val bee = (Bee) entity;
        bee.setGatheringBlock(null);
        beeService.getTargetMobs().clear();
        beeService.getTokens().clear();
    }

}
