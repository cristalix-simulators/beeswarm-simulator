package dev.matswuuu.beeswarm.mod.event.entity;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.entity.AbstractEntity;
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
