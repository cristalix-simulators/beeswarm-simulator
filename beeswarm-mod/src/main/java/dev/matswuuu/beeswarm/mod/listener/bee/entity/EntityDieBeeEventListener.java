package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityDieBeeEventListener implements EventListener<EntityDieEvent> {

    BeeService beeService;

    @Override
    public Class<EntityDieEvent> getEventClass() {
        return EntityDieEvent.class;
    }

    @Override
    public void onEvent(EntityDieEvent event) {
        val entity = event.getEntity();
        if (entity instanceof ClientBee) beeService.removeBee((ClientBee) entity);
    }

}
