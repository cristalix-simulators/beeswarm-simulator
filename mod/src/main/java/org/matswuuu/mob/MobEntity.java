package org.matswuuu.mob;

import dev.xdark.clientapi.entity.Entity;
import org.matswuuu.entity.AbstractEntity;

import java.util.UUID;


public abstract class MobEntity extends AbstractEntity {
    public MobEntity(UUID uuid, double speed, Entity entity) {
        super(uuid, speed, entity);
    }
}
