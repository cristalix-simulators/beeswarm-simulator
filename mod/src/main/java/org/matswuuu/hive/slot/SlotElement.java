package org.matswuuu.hive.slot;

import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.Model3D;
import ru.cristalix.enginex.model.ResourceModel;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SlotElement extends Model3D {
    V3 v3;
    V3 midV3;
    AxisAlignedBB mid;

    public SlotElement(double x, double y, double z) {
        super(
                ResourceModel.loadModelFromJar("assets/slot/slot.obj"),
                ResourceLocation.of("assets/slot/texture.png")
        );

        v3 = new V3(x, y, z);
        midV3 = v3.clone().add(0.5, -0.4, 0.5);
        mid = AxisAlignedBB.of(x, y - 0.9, z, x  + 0.5, y - 0.4, z + 0.5);

        setPos(new V3(x, y, z));
    }

    public final AxisAlignedBB getBox() {
        return boundingBox;
    }
}
