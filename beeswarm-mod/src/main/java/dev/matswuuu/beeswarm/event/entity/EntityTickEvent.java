package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntityTickEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityTickEvent(T entity) {
        super(entity);
    }

}
