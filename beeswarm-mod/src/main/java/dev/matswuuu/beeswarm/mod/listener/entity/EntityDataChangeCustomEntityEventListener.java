package dev.matswuuu.beeswarm.mod.listener.entity;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.data.entity.BedrockEntity;
import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.data.entity.TexturedEntity;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.entity.EntityService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.event.entity.EntityDataChange;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityDataChangeCustomEntityEventListener
        implements EventListener<EntityDataChange> {

    EntityService entityService;
    BeeService beeService;

    private ClientEntity getClientEntity(Entity entity) {
        val nbt = entity.getCustomNbt();

        if (nbt.hasKey(NBTKey.MODEL)) {
            return new BedrockEntity(entity);
        } else if (nbt.hasKey(NBTKey.TEXTURE)) {
            return new TexturedEntity(entity);
        }

        return null;
    }

    private void updateNbt(ClientEntity entity) {
        val nbt = entity.getEntity().getCustomNbt();

        if (nbt.getBoolean(NBTKey.TARGET)) {
            beeService.addTarget(entity);
        }
    }

    @Override
    public Class<EntityDataChange> getEventClass() {
        return EntityDataChange.class;
    }

    @Override
    public void onEvent(EntityDataChange event) {
        val entity = event.getEntity();
        if (!(entity instanceof EntityLivingBase)) return;

        val entityId = entity.getUniqueID();
        var clientEntity = entityService.getEntity(entityId);
        if (clientEntity != null) {
            updateNbt(clientEntity);
            return;
        }

        clientEntity = getClientEntity(entity);
        if (clientEntity != null) {
            entityService.addEntity(clientEntity);
        }
    }

}
