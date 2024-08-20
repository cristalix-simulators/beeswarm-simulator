package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntityDieEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityDieEvent(T entity) {
        super(entity);
    }

}
