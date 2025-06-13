package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.ClientEntity;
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
