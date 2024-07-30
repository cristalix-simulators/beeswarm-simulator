package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@UtilityClass
public class EntityUtil {

    public boolean intersectsEntity(AxisAlignedBB bb1, AxisAlignedBB bb2) {
        return bb1.intersects(bb2);
    }

    public boolean intersectsEntity(AbstractEntity<?, ?> abstractEntity1,
                                    AbstractEntity<?, ?> abstractEntity2) {
        return intersectsEntity(
                abstractEntity1.getEntity().getEntityBoundingBox(),
                abstractEntity2.getEntity().getEntityBoundingBox()
        );
    }

    public boolean intersectsPlayer(AbstractEntity<?, ?> abstractEntity) {
        return intersectsEntity(
                Enginex.getPlayer().getEntityBoundingBox(),
                abstractEntity.getEntity().getEntityBoundingBox()
        );
    }

    public V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }

    public V3 getPlayerV3() {
        return getEntityV3(Enginex.getPlayer());
    }

}
