package org.matswuuu.hive.bee.token;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeToken extends AbstractEntity {
    long timeCreated = System.currentTimeMillis();
    UUID uuid;
    V3 loc;
    AxisAlignedBB aabb;

    public BeeToken(Entity entity, UUID uuid, V3 loc, AxisAlignedBB aabb) {
        super(0, entity);
        this.uuid = uuid;
        this.loc = loc;
        this.aabb = aabb;
    }
}
