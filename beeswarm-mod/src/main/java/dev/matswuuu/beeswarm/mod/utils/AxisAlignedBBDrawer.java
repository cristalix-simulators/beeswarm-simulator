package dev.matswuuu.beeswarm.mod.utils;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class AxisAlignedBBDrawer {

    private final Map<V3, AxisAlignedBB> points = new HashMap<>();

    static {
        Enginex.registerEvent(RenderPass.class, event -> {
            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            GlStateManager.depthMask(false);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();

            for (val e : points.entrySet()) {
                val key = e.getKey();
                val box = e.getValue();

                val x = key.getX() - (entity.getX() - prevX) * pt - prevX;
                val y = key.getY() - (entity.getY() - prevY) * pt - prevY;
                val z = key.getZ() - (entity.getZ() - prevZ) * pt - prevZ;

                val minX = box.getMinX() + x;
                val minY = box.getMinY() + y;
                val minZ = box.getMinZ() + z;
                val maxX = box.getMaxX() + x;
                val maxY = box.getMaxY() + y;
                val maxZ = box.getMaxZ() + z;

                Palette.RED.apply();
                val tessellator = Enginex.getTessellator();
                val buffer = Enginex.getBufferBuilder();

                buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION);
                buffer.pos(minX, minY, minZ).endVertex();
                buffer.pos(maxX, minY, minZ).endVertex();
                buffer.pos(maxX, minY, maxZ).endVertex();
                buffer.pos(minX, minY, maxZ).endVertex();
                buffer.pos(minX, minY, minZ).endVertex();
                tessellator.draw();

                buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION);
                buffer.pos(minX, maxY, minZ).endVertex();
                buffer.pos(maxX, maxY, minZ).endVertex();
                buffer.pos(maxX, maxY, maxZ).endVertex();
                buffer.pos(minX, maxY, maxZ).endVertex();
                buffer.pos(minX, maxY, minZ).endVertex();
                tessellator.draw();

                buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
                buffer.pos(minX, minY, minZ).endVertex();
                buffer.pos(minX, maxY, minZ).endVertex();
                buffer.pos(maxX, minY, minZ).endVertex();
                buffer.pos(maxX, maxY, minZ).endVertex();
                buffer.pos(maxX, minY, maxZ).endVertex();
                buffer.pos(maxX, maxY, maxZ).endVertex();
                buffer.pos(minX, minY, maxZ).endVertex();
                buffer.pos(minX, maxY, maxZ).endVertex();
                tessellator.draw();
            }

            GlStateManager.enableTexture2D();
            GlStateManager.enableCull();
            GlStateManager.enableBlend();
            GlStateManager.depthMask(true);
        });
    }

    public void addPoint(double x, double y, double z, AxisAlignedBB box) {
        points.put(new V3(x, y, z), box);
    }

    public void removePoint(int x, int y, int z) {
        for (val k : points.keySet()) {
            if ((k.getX() == x) && (k.getY() == y) && (k.getZ() == z))
                points.remove(k);
        }
    }

}
