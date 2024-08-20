package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntitySpawnEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    public EntitySpawnEvent(T entity) {
        super(entity);
    }

}
