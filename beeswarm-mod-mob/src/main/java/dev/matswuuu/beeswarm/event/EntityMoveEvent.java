package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.ClientEntity;

public class EntityMoveEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    public EntityMoveEvent(T entity) {
        super(entity);
    }

}
