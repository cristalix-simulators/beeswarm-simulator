package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntitySpawnEvent extends AbstractEntityEvent {

    public EntitySpawnEvent(AbstractEntity<?, ?> entity) {
        super(entity);
    }

}
