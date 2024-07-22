package dev.matswuuu.beeswarm.utils.line;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.SimpleDrawer;

import java.util.*;

@UtilityClass
public class LineDrawer {

    private final Set<Line> lines = new HashSet<>();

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
            val iterator = lines.iterator();
            while (iterator.hasNext()) {
                val line = iterator.next();
                SimpleDrawer.drawLine(line.getPoint1(), line.getPoint2(), line.getWidth(), line.getColor());

                if (line.getTimeCreated() < current - line.getRemoveAfter())
                    iterator.remove();
            }
        });
    }

    public void add(Line line) {
        lines.add(line);
    }

    public void remove(Line line) {
        lines.remove(line);
    }

}
