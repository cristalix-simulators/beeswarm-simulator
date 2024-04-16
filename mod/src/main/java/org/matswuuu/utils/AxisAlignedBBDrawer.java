package org.matswuuu.utils;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.Palette;

import java.util.HashMap;
import java.util.Map;

public class AxisAlignedBBDrawer {
    private static final Map<Triple<Integer, Integer, Integer>, AxisAlignedBB> points = new HashMap<>();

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

                val x = key.getFirst() - (entity.getX() - prevX) * pt - prevX;
                val y = key.getSecond() - (entity.getY() - prevY) * pt - prevY;
                val z = key.getThird() - (entity.getZ() - prevZ) * pt - prevZ;

                val minX = box.getMinX() + x;
                val minY = box.getMinY() + y;
                val minZ = box.getMinZ() + z;
                val maxX = box.getMaxX() + x;
                val maxY = box.getMaxY() + y;
                val maxZ = box.getMaxZ() + z;

                Palette.RED.getColor().apply();
                val tessellator = Enginex.getClientApi().tessellator();
                val buffer = tessellator.getBufferBuilder();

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

    public static void addPoint(int x, int y, int z, AxisAlignedBB box) {
        points.put(new Triple<>(x, y, z), box);
    }

    public static void removePoint(int x, int y, int z) {
        for (val k : points.keySet()) {
            if (k.getFirst() == x && k.getSecond() == y && k.getThird() == z)
                points.remove(k);
        }
    }
}
