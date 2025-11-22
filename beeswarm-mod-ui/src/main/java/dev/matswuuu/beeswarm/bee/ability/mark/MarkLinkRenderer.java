package dev.matswuuu.beeswarm.bee.ability.mark;

import dev.xdark.clientapi.event.render.EntitiesRenderPost;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkLinkRenderer {

    Color color;

    public MarkLinkRenderer(List<MarkZone> marks) {
//        Enginex.registerEvent(EntitiesRenderPost.class, event -> {
//            if (marks.size() < 2) return;
//
//            val positions = new ArrayList<V3>();
//            for (val mark : marks) {
//                positions.add(mark.getPos().add(new V3(0, 3.05, 0)));
//            }
//
//            try {
//                renderLinePath(sortByNearest(positions), 4, color);
//            } catch (Exception ignore) {
//
//            }
//        });
    }

    private List<V3> sortByNearest(List<V3> zones) {
        if (zones.isEmpty()) return zones;

        val result = new ArrayList<V3>();
        val used = new HashSet<V3>();

        var current = zones.get(0);
        result.add(current);
        used.add(current);

        while (result.size() < zones.size()) {
            V3 nearest = null;
            var nearestDist = Double.MAX_VALUE;

            for (val p : zones) {
                if (used.contains(p)) continue;
                var dist = current.squaredDistance(p);
                if (dist < nearestDist) {
                    nearestDist = dist;
                    nearest = p;
                }
            }

            result.add(nearest);
            used.add(nearest);
            current = nearest;
        }

        return result;
    }

    private void renderLinePath(List<V3> zones, float width, Color color) {
        GL11.glLineWidth(width);
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.disableDepth();

        val entity = Enginex.getMinecraft().getRenderViewEntity();
        val partialTicks = Enginex.getRenderPartialTicks();
        val prevX = entity.getPrevX();
        val prevY = entity.getPrevY();
        val prevZ = entity.getPrevZ();
        val relX = (entity.getX() - prevX) * partialTicks + prevX;
        val relY = (entity.getY() - prevY) * partialTicks + prevY;
        val relZ = (entity.getZ() - prevZ) * partialTicks + prevZ;

        val tessellator = Enginex.getTessellator();
        val buffer = tessellator.getBufferBuilder();

        val r = color.getIntR();
        val g = color.getIntG();
        val b = color.getIntB();
        val a = color.getIntAlpha();

        buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (val v : zones) {
            val x = v.getX() - relX;
            val y = v.getY() - relY;
            val z = v.getZ() - relZ;
            buffer.pos(x, y, z).color(r, g, b, a).endVertex();
        }

        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.enableCull();
        GlStateManager.enableDepth();
        GL11.glLineWidth(1);
    }

}
