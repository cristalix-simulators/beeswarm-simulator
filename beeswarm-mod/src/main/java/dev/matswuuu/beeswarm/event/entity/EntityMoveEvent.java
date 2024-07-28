package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntityMoveEvent extends AbstractEntityEvent {

    public EntityMoveEvent(AbstractEntity<?, ?> entity) {
        super(entity);
    }

}
