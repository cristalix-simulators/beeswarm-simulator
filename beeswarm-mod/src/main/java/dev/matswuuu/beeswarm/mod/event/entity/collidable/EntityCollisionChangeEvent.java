package dev.matswuuu.beeswarm.mod.event.entity.collidable;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import dev.matswuuu.beeswarm.mod.entity.Collidable;
import dev.matswuuu.beeswarm.mod.event.entity.AbstractEntityEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityCollisionChangeEvent<T extends AbstractEntity<?, ?> & Collidable> extends AbstractEntityEvent<T> {

    boolean intersected;

    @SuppressWarnings("unchecked")
    public EntityCollisionChangeEvent(Collidable entity, boolean intersected) {
        super((T) entity);
        this.intersected = intersected;
    }

}
