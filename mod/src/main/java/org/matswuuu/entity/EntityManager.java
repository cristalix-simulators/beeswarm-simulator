package org.matswuuu.entity;

import dev.xdark.clientapi.entity.Entity;
import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

public interface EntityManager {
    void createEntity(ModTransfer data);

    default V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }

    default V3 getEntityV3(AbstractEntity abstractEntity) {
        return getEntityV3(abstractEntity.getEntity());
    }

    default float getYaw(V3 v1, V3 v2) {
        val dx = v1.getX() - v2.getX();
        val dz = v1.getZ() - v2.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180.0);
    }
}
