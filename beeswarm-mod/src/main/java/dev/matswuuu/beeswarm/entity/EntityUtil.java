package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.Entity;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@UtilityClass
public class EntityUtil {

    public boolean intersectsEntity(Entity entity1, Entity entity2) {
        val bb1 = entity1.getEntityBoundingBox();
        val bb2 = entity2.getEntityBoundingBox();
        return bb1.intersects(bb2);
    }

    public boolean intersectsEntity(AbstractEntity<?, ?> abstractEntity1,
                                    AbstractEntity<?, ?> abstractEntity2) {
        return intersectsEntity(abstractEntity1.getEntity(), abstractEntity2.getEntity());
    }

    public boolean intersectsPlayer(Entity entity) {
        return intersectsEntity(Enginex.getPlayer(), entity);
    }

    public boolean intersectsPlayer(AbstractEntity<?, ?> abstractEntity) {
        return intersectsEntity(Enginex.getPlayer(), abstractEntity.getEntity());
    }

    public V3 getEntityV3(Entity entity) {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }

    public V3 getPlayerV3() {
        return getEntityV3(Enginex.getPlayer());
    }

}
