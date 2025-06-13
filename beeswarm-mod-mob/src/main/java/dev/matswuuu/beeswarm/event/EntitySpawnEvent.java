package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.ClientEntity;

public class EntitySpawnEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    public EntitySpawnEvent(T entity) {
        super(entity);
    }

}
