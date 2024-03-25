package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.mob.MobEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class BeeEntity extends AbstractEntity {
    ItemStack texture;

    V3 gatheringBlock;
    boolean movingToPlayer;
    int rotations = 0;
    long lastAttack = 0;

    public BeeEntity(UUID uuid, Entity entity, ItemStack texture) {
        super(uuid,0.02, entity);
        this.texture = texture;
    }
}
