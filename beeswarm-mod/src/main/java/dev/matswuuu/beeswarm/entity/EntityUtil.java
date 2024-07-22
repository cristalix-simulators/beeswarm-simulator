package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.Entity;
import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.util.V3;

@UtilityClass
public class EntityUtil {

    public V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }

}
