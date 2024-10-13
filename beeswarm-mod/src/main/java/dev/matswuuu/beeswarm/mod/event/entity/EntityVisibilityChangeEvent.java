package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityVisibilityChangeEvent<T extends AbstractEntity<?, ?>> extends AbstractEntityEvent<T> {

    boolean visible;

    public EntityVisibilityChangeEvent(T entity, boolean visible) {
        super(entity);
        this.visible = visible;
    }

}
