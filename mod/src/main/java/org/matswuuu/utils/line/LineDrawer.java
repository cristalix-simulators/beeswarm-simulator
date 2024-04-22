package org.matswuuu.utils.line;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LineDrawer {

    Map<UUID, Line> points = new HashMap<>();

    static {
        Enginex.registerEvent(RenderPass.class, event -> {
            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val x = (entity.getX() - prevX) * pt - prevX;
            val y = (entity.getY() - prevY) * pt - prevY;
            val z = (entity.getZ() - prevZ) * pt - prevZ;

            for (val line : points.values()) {
                GlStateManager.translate(-x, -y, -z);
                SimpleDrawer.drawLine(line.getPoint1(), line.getPoint2(), line.getWidth(), line.getColor());
            }
        });
    }

    public void add(UUID uuid, Line line) {
        points.put(uuid, line);
    }

    public void remove(UUID uuid) {
        points.remove(uuid);
    }

}
