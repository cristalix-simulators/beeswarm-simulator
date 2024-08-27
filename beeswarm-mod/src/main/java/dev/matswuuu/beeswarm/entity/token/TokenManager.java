package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.event.entity.*;
import dev.matswuuu.beeswarm.event.entity.collidable.EntityCollisionChangeEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;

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

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        // todo: check usefullness
        modTransferManager.registerChannel("bss:spawn_token", Token.class,
                token -> new EntitySpawnEvent<>(token).call());
    }

}
