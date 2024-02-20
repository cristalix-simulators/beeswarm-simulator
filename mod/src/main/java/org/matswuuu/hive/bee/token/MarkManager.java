package org.matswuuu.hive.bee.token;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import lombok.var;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Model3D;
import ru.cristalix.enginex.model.ResourceModel;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.Color;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MarkManager {
    private static final Map<V3, V3> locs = new HashMap<>();

    public static void initialize() {
        Enginex.registerEvent(RenderPass.class, event -> {
            val pt = Enginex.getRenderPartialTicks();
            val entity = Enginex.getMinecraft().getRenderViewEntity();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val x = (entity.getX() - prevX) * pt + prevX;
            val y = (entity.getY() - prevY) * pt + prevY;
            val z = (entity.getZ() - prevZ) * pt + prevZ;

            locs.forEach((l1, l2) -> {
                val aabb = AxisAlignedBB.of(
                        l1.getX(), l1.getY() + 0.01, l1.getZ(),
                        l2.getX(), l2.getY() + 0.01, l2.getZ()
                );

                val minX = aabb.getMinX();
                val minZ = aabb.getMinZ();
                val maxX = aabb.getMaxX();
                val maxY = aabb.getMaxY();
                val maxZ = aabb.getMaxZ();

                GlStateManager.translate(-x, -y, -z);
                GlStateManager.glLineWidth(5);
                GlStateManager.disableLighting();
                GlStateManager.disableTexture2D();
                GlStateManager.disableAlpha();
                GlStateManager.shadeModel(GL11.GL_SMOOTH);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                GlStateManager.disableCull();
                GlStateManager.depthMask(false);

                var tessellator = Enginex.getClientApi().tessellator();
                var bufferBuilder = tessellator.getBufferBuilder();

                new Color(255, 0, 0).apply(100);

                bufferBuilder.begin(3, DefaultVertexFormats.POSITION);
                bufferBuilder.pos(minX, maxY, minZ).endVertex();
                bufferBuilder.pos(minX, maxY, minZ).endVertex();
                bufferBuilder.pos(maxX, maxY, minZ).endVertex();
                bufferBuilder.pos(maxX, maxY, maxZ).endVertex();
                bufferBuilder.pos(minX, maxY, maxZ).endVertex();
                bufferBuilder.pos(minX, maxY, minZ).endVertex();
                tessellator.draw();

                GlStateManager.depthMask(true);
                GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
                GlStateManager.shadeModel(GL11.GL_FLAT);
                GlStateManager.enableTexture2D();
                GlStateManager.enableAlpha();
            });
        });
    }

    public static void createMark(ModTransfer data) {
        val modelMark = new Model3D(
            ResourceModel.loadModelFromJar("assets/slot/slot.obj"),
            ResourceLocation.of("assets/slot/texture.png")
        );

        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val radius = data.readInt();

        val loc1 = new V3(x + radius, y, z + radius);
        val loc2 = new V3(x - radius, y, z - radius);

        locs.put(loc1, loc2);

        modelMark.setPos(new V3(x, y, z));
        WorldContext.add(modelMark);
    }
}
