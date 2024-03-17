package org.matswuuu.entity;

import dev.xdark.clientapi.entity.Entity;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

public interface EntityManager {
    void createEntity(ModTransfer data);

    static V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }
}
