package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;

public class EntityMoveEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityMoveEvent(T entity) {
        super(entity);
    }

}
