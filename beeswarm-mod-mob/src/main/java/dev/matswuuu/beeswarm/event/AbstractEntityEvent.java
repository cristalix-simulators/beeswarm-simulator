package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractEntityEvent<T extends ClientEntity> extends AbstractEvent {

    T entity;

}
