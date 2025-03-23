package dev.matswuuu.beeswarm.mod.listener.entity;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.entity.EntityService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityDieTargetEventListener
        implements EventListener<EntityDieEvent> {

    BeeService beeService;

    @Override
    public Class<EntityDieEvent> getEventClass() {
        return EntityDieEvent.class;
    }

    @Override
    public void onEvent(EntityDieEvent event) {
        val clientEntity = event.getEntity();
        beeService.removeTarget(clientEntity);
    }

}
