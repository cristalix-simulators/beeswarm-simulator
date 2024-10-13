package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;

public class EntityTickEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityTickEvent(T entity) {
        super(entity);
    }

}
