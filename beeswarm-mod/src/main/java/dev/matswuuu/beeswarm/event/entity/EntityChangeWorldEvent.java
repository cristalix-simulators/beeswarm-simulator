package dev.matswuuu.beeswarm.event.entity;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityChangeWorldEvent extends AbstractEntityEvent {

    String from;
    String to;

    public EntityChangeWorldEvent(AbstractEntity<?, ?> entity, String from, String to) {
        super(entity);
        this.from = from;
        this.to = to;
    }

}
