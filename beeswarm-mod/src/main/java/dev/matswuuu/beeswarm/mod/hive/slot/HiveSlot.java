package dev.matswuuu.beeswarm.mod.hive.slot;

import dev.xdark.clientapi.math.Vec3i;
import lombok.*;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.math.V3;
import dev.xdark.clientapi.entity.Entity;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlot extends Container {

    Text text;
    Vec3i blockPos;
    V3 mid;

    public HiveSlot(V3 mid) {
        this.text = new Text()
                .setScale(0.16)
                .setOriginAndAlign(new V3(0.8, 0.8, 0.05));
        this.blockPos = Vec3i.of((int) mid.getX(), (int) mid.getY(), (int) mid.getZ());
        this.mid = mid.clone().add(0.5, -0.25, 0.5);

        setSize(new V3(16, 16, 16));
        setOrigin(new V3(0.5, 0.5, 0.5));
        addChild(text);
        setRenderDebugBoxIfDisabled(false);
    }

    public void setEntity(Entity entity) {
        setRotationY(entity.getRotationYaw() + 180);
        setPos(entity.getX(), entity.getY(), entity.getZ() + 0.5 - 0.03125);
    }

    public void setLevel(int level) {
        text.setValue(level > 0 ? String.valueOf(level) : "");
    }

}
