package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;
import dev.xdark.clientapi.entity.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlot extends Container {

    Text text;
    V3 mid;

    @NonFinal
    Entity entity;

    public void setEntity(Entity entity) {
        this.entity = entity;

        text.setValue("12");
//        System.out.println(EntityUtil.getEntityV3(entity));

        addChild(text);

        setPos(EntityUtil.getEntityV3(entity).subtract(0.5, 0.5, 0.03125));
        setSize(new V3(16, 16, 16));
        setFrustumCulling(false);
        setRotationY(entity.getRotationYaw() * -1);

        text.setOriginAndAlign(new V3(0.5, 0.5, 1))         ;
//        System.out.println(entity.getRotationYaw());
    }

}
