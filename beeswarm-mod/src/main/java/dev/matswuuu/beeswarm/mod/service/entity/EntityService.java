package dev.matswuuu.beeswarm.mod.service.entity;

import dev.matswuuu.beeswarm.mod.data.entity.BedrockEntity;
import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.data.entity.TexturedEntity;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.event.entity.EntityDataChange;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityService implements Manager {

    Map<UUID, ClientEntity> trackingEntities = new HashMap<>();

    private ClientEntity getClientEntity(EntityLivingBase entity) {
        val nbt = entity.getCustomNbt();

        ClientEntity clientEntity = null;
        if (nbt.hasKey("bss-model")) {
            clientEntity = new BedrockEntity(entity);
        } else if (nbt.hasKey("bss-texture")) {
            clientEntity = new TexturedEntity(entity);
        }

        return clientEntity;
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(EntityDataChange.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof EntityLivingBase)) return;

            val entityId = entity.getUniqueID();
            if (trackingEntities.containsKey(entityId)) return;

            val clientEntity = getClientEntity((EntityLivingBase) entity);
            if (clientEntity != null) {
                val oldClientEntity = trackingEntities.put(entityId, clientEntity);
                if (oldClientEntity != null) oldClientEntity.remove();
            }
        });
        Enginex.registerEvent(EntityDespawn.class, event -> {
            val entityId = event.getEntity().getUniqueID();
            val bedrockEntity = trackingEntities.remove(entityId);
            if (bedrockEntity != null) bedrockEntity.remove();
        });
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            trackingEntities.values().forEach(ClientEntity::remove);
            trackingEntities.clear();
        });
    }

}
