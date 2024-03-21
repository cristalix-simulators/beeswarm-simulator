package org.matswuuu.hive.bee.abilities.mark;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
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

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkManager {
    long time;
    AxisAlignedBB aabb;
    Model3D model;

    boolean wasInside;

    public MarkManager() {
        Enginex.registerEvent(RenderPass.class, event -> {
            if (model == null) return;

            if (time < System.currentTimeMillis() - duration * 1_000) {
                WorldContext.remove(model);
                model = null;

                new ModTransfer()
                        .writeBoolean(false)
                        .send("beeswarm:mark_move");

                return;
            }

            val pt = Enginex.getRenderPartialTicks();
            val entity = Enginex.getMinecraft().getRenderViewEntity();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val x = (entity.getX() - prevX) * pt + prevX;
            val y = (entity.getY() - prevY) * pt + prevY;
            val z = (entity.getZ() - prevZ) * pt + prevZ;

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

            new Color(0, 255, 0).apply(100);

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

        Enginex.registerEvent(GameLoop.class, event -> {
            val intersects = Enginex.getPlayer().getEntityBoundingBox().intersects(aabb);

            if (wasInside && !intersects) {
                wasInside = false;
                new ModTransfer()
                        .writeBoolean(false)
                        .send("beeswarm:mark_move");
            } else if (!wasInside && intersects) {
                wasInside = true;
                new ModTransfer()
                        .writeBoolean(true)
                        .send("beeswarm:mark_move");
            }
        });

        ModTransfer.registerChannel("bss:create_mark", this::createMark);
    }

    public void createMark(ModTransfer data) {
        if (model != null) WorldContext.remove(model);

        time = System.currentTimeMillis() + duration * 1_000;

        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val radius = data.readInt();

        val loc1 = new V3(x + radius, y, z + radius);
        val loc2 = new V3(x - radius, y, z - radius);

        aabb = AxisAlignedBB.of(
                loc1.getX() + 1, loc1.getY() + 0.01, loc1.getZ() + 1,
                loc2.getX(), loc2.getY() + 0.01, loc2.getZ()
        );

        model = new Model3D(
                ResourceModel.loadModelFromJar("assets/slot/slot.obj"),
                ResourceLocation.of("assets/slot/texture.png")
        );

        model.setPos(new V3(x, y, z));
        WorldContext.add(model);
    }
}
