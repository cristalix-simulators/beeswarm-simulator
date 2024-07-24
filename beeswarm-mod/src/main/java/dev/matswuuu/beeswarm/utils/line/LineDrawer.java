package dev.matswuuu.beeswarm.utils.line;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;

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
                val pos1 = line.getPoint1();
                val pos2 = line.getPoint2();

                line.getColor().apply();
                GlStateManager.disableTexture2D();
                GlStateManager.glLineWidth(line.getWidth());
                Tessellator tessellator = Enginex.getClientApi().tessellator();
                BufferBuilder buffer = tessellator.getBufferBuilder();
                buffer.begin(3, DefaultVertexFormats.POSITION);
                buffer.pos(pos1.getX(), pos1.getY(), pos1.getZ()).endVertex();
                buffer.pos(pos2.getX(), pos2.getY(), pos2.getZ()).endVertex();
                tessellator.draw();
                GlStateManager.enableTexture2D();
                GlStateManager.glLineWidth(1.0F);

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
