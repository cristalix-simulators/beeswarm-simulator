package org.matswuuu.hive.slot;

import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.resource.ResourceLocation;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Model3D;
import ru.cristalix.enginex.model.ResourceModel;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class SlotElement extends Model3D {
    private final UUID uuid;

    public SlotElement(UUID uuid, double x, double y, double z) {
        super(
                ResourceModel.loadModelFromJar("assets/json/slot/slot.obj"),
                ResourceLocation.of("assets/json/slot/texture.png")
        );
        this.uuid = uuid;

        setPos(new V3(x, y, z));
        WorldContext.add(this);
    }

    public final AxisAlignedBB getBox() {
        return boundingBox;
    }

    public final void onClick() {
        new ModTransfer()
                .writeUUID(uuid)
                .send("beeswarm:click_slot");
    }
}
