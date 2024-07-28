package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityCollisionChangeEvent extends AbstractEntityEvent {

    boolean intersects;

    public EntityCollisionChangeEvent(AbstractEntity<?, ?> entity, boolean intersects) {
        super(entity);
        this.intersects = intersects;
    }

}
