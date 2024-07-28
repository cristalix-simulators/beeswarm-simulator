package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;

public class EntityDieEvent extends AbstractEntityEvent {

    public EntityDieEvent(AbstractEntity<?, ?> entity) {
        super(entity);
    }

}
