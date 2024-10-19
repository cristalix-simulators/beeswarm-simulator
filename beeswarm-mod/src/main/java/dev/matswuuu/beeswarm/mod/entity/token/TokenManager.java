package dev.matswuuu.beeswarm.mod.entity.token;

import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.AbilityReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.event.entity.AbstractEntityEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.collidable.EntityCollisionChangeEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;

public class TokenManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, this::removeEntity);
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, this::removeEntity);
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new TokenReader());
    }

    private void removeEntity(AbstractEntityEvent<?> event) {
        val entity = event.getEntity();
        if (entity instanceof Token) new EntityDieEvent<>(entity).call();
    }

}
