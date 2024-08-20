package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntityMoveEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityMoveEvent(T entity) {
        super(entity);
    }

}
