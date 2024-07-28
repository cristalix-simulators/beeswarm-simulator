package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityVisibilityChangeEvent extends AbstractEntityEvent {

    boolean visible;

    public EntityVisibilityChangeEvent(AbstractEntity<?, ?> entity, boolean visible) {
        super(entity);
        this.visible = visible;
    }

}
