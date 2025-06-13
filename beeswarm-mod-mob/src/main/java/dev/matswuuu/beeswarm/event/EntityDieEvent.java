package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.ClientEntity;

public class EntityDieEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    public EntityDieEvent(T entity) {
        super(entity);
    }

}
