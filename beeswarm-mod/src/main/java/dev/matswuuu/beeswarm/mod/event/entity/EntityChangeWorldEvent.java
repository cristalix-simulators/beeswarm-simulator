package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EntityChangeWorldEvent<T extends ClientEntity> extends AbstractEntityEvent<T> {

    String from;
    String to;

    public EntityChangeWorldEvent(T entity, String from, String to) {
        super(entity);
        this.from = from;
        this.to = to;
    }

}
