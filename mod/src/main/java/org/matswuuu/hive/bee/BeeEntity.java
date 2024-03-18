package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class BeeEntity extends AbstractEntity {
    final UUID uuid;

    ItemStack texture;

    long untilStop = 0;
    double animationStep = 0;

    boolean movingBack = false;
    boolean movingToPlayer = false;
    boolean gathering = false;

    V3 currentPollen;

    public BeeEntity(Entity entity, UUID uuid) {
        super(0.015, entity);
        this.uuid = uuid;
    }
}
