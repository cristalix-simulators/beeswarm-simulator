package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;

public class EntityDieEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntityDieEvent(T entity) {
        super(entity);
    }

}
