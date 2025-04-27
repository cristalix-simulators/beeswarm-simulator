package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;

public class EntitySpawnEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    public EntitySpawnEvent(T entity) {
        super(entity);
    }

}
