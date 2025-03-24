package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.bee.ClientBeeEntityController;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@Component
@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityChangeWorldBeeEventListener implements EventListener<EntityChangeWorldEvent> {

    BeeService beeService;
    ClientBeeEntityController beeEntityController;

    @Override
    public Class<EntityChangeWorldEvent> getEventClass() {
        return EntityChangeWorldEvent.class;
    }

    @Override
    public void onEvent(EntityChangeWorldEvent event) {
        val entity = event.getEntity();
        if (!(entity instanceof ClientBee)) return;

        val bee = (ClientBee) entity;
        bee.setTarget(null);
        beeService.getTargetMobs().clear();
        bee.setToken(null);

        val handler = beeEntityController.getHandler(BeeGatherHandler.class);
        val playerId = Enginex.getPlayer().getUniqueID();
        handler.removeData(playerId, bee.getIndex());
    }

}
