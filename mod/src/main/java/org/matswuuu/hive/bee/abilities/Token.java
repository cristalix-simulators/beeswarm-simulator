package org.matswuuu.hive.bee.abilities;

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
public final class Token extends AbstractEntity {
    long timeCreated = System.currentTimeMillis();
    UUID tokenUuid;
    UUID beeUuid;
    V3 loc;
    AxisAlignedBB aabb;

    public Token(Entity entity, UUID uuid, UUID beeUuid, V3 loc, AxisAlignedBB aabb) {
        super(0, entity);
        this.tokenUuid = uuid;
        this.beeUuid = beeUuid;
        this.loc = loc;
        this.aabb = aabb;
    }
}
