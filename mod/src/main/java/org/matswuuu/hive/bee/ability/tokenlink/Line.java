package org.matswuuu.hive.bee.ability.tokenlink;

import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.event.render.RenderTickPost;
import dev.xdark.clientapi.event.render.RenderTickPre;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Line extends AbstractElement {

    Map<V3, V3> points = new HashMap<>();

    public Line() {
        points.put(new V3(0, 105, 0), new V3(10, 110, 10));

//        Enginex.registerEvent(RenderTickPost.class, event -> {
//            val minecraft = Enginex.getMinecraft();
//            val entity = minecraft.getRenderViewEntity();
//
//            val pt = minecraft.getTimer().getRenderPartialTicks();
//            val prevX = entity.getPrevX();
//            val prevY = entity.getPrevY();
//            val prevZ = entity.getPrevZ();
//
//            GlStateManager.disableTexture2D();
//            GlStateManager.glLineWidth(1);
//
//            for (val e : points.entrySet()) {
//                val p1 = e.getKey();
//                val p2 = e.getValue();
//
//                val x = (entity.getX() - prevX) * pt - prevX;
//                val y = (entity.getY() - prevY) * pt - prevY;
//                val z = (entity.getZ() - prevZ) * pt - prevZ;
//                val v3 = new V3(x, y, z);
//
//                Tessellator tessellator = Enginex.getClientApi().tessellator();
//                BufferBuilder buffer = tessellator.getBufferBuilder();
//                buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
//
//                buffer.pos(p1.getX() + x, p1.getY() + y, p1.getZ() + z)
//                        .color(255, 255, 255, 100)
//                        .endVertex();
//                buffer.pos(p2.getX() + x, p2.getY() + y, p2.getZ() + z)
//                        .color(255, 255, 255, 100)
//                        .endVertex();
//                tessellator.draw();
//
//                GlStateManager.enableTexture2D();
//                GlStateManager.glLineWidth(1);
//
//
////                SimpleDrawer.drawLine(p1.add(v3), p2.add(v3), 3, Palette.RED.getColor());
//            }
//
//            GlStateManager.enableTexture2D();
//            GlStateManager.glLineWidth(1);
//        });
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        val minecraft = Enginex.getMinecraft();
        val entity = minecraft.getRenderViewEntity();

        val prevX = entity.getPrevX();
        val prevY = entity.getPrevY();
        val prevZ = entity.getPrevZ();

        GlStateManager.disableTexture2D();
        GlStateManager.glLineWidth(1);

        for (val e : points.entrySet()) {
            val p1 = e.getKey();
            val p2 = e.getValue();

            val x = (entity.getX() - prevX) * partialTicks - prevX;
            val y = (entity.getY() - prevY) * partialTicks - prevY;
            val z = (entity.getZ() - prevZ) * partialTicks - prevZ;
            val v3 = new V3(x, y, z);

            Tessellator tessellator = Enginex.getClientApi().tessellator();
            BufferBuilder buffer = tessellator.getBufferBuilder();
            buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);

            buffer.pos(p1.getX() + x, p1.getY() + y, p1.getZ() + z)
                    .color(255, 255, 255, 100)
                    .endVertex();
            buffer.pos(p2.getX() + x, p2.getY() + y, p2.getZ() + z)
                    .color(255, 255, 255, 100)
                    .endVertex();
            tessellator.draw();

            GlStateManager.enableTexture2D();
            GlStateManager.glLineWidth(1);


//                SimpleDrawer.drawLine(p1.add(v3), p2.add(v3), 3, Palette.RED.getColor());
        }

        GlStateManager.enableTexture2D();
        GlStateManager.glLineWidth(1);
    }

}
