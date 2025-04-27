package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;

public class EntityMoveEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    public EntityMoveEvent(T entity) {
        super(entity);
    }

}
