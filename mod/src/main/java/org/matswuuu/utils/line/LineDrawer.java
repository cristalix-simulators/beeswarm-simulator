package org.matswuuu.utils.line;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.Color;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LineDrawer {

    final Set<Line> points = new HashSet<>();

    static {
        Enginex.registerEvent(RenderPass.class, event -> {
            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val x = -(entity.getX() - prevX) * pt - prevX;
            val y = -(entity.getY() - prevY) * pt - prevY;
            val z = -(entity.getZ() - prevZ) * pt - prevZ;

            GlStateManager.translate(x, y, z);

            val current = System.currentTimeMillis();
            val iterator = points.iterator();
            while (iterator.hasNext()) {
                val line = iterator.next();
                SimpleDrawer.drawLine(line.getPoint1(), line.getPoint2(), line.getWidth(), line.getColor());

                if (line.getTimeCreated() < current - line.getRemoveAfter())
                    iterator.remove();
            }
        });
    }

    public void add(Line line) {
        points.add(line);
    }

    public void remove(Line line) {
        points.remove(line);
        line.remove();
    }

}
