package dev.matswuuu.beeswarm.mod.entity.token;

import dev.matswuuu.beeswarm.mod.data.entity.token.Token;
import dev.matswuuu.beeswarm.mod.event.entity.AbstractEntityEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.collidable.EntityCollisionChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;

@Component
public class TokenManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, this::removeEntity);
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, this::removeEntity);
    }

    private void removeEntity(AbstractEntityEvent<?> event) {
        val entity = event.getEntity();
        if (entity instanceof Token) new EntityDieEvent<>(entity).call();
    }

}
