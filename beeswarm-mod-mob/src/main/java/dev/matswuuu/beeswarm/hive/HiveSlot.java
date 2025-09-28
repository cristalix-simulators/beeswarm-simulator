package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import dev.matswuuu.beeswarm.world.event.WorldChangeEvent;
import dev.xdark.clientapi.math.Vec3i;
import lombok.*;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.V3;
import dev.xdark.clientapi.entity.Entity;
import lombok.experimental.FieldDefaults;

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

        registerEvent(ElementWorldChangeEvent.class, event ->
                setEnabled(event.getTo().equals(WorldName.START)));
    }

    public void setEntity(Entity entity) {
        setRotationY(entity.getRotationYaw() + 180);
        setPos(entity.getX(), entity.getY(), entity.getZ() + 0.5 - 0.03125);
    }

    public void setLevel(int level) {
        text.setValue(level > 0 ? String.valueOf(level) : "");
    }

}
