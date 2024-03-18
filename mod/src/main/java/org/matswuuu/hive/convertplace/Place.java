package org.matswuuu.hive.convertplace;

import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import org.matswuuu.utils.Triple;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Place {
    final List<Triple<Double, Double, Double>> cache = new ArrayList<>();

    boolean isWasInside;

    public Place(double placeX, double placeY, double placeZ, double angles,
                 double radius, int red, int green, int blue) {
        val clientApi = Enginex.getClientApi();
        val mc = clientApi.minecraft();

        Enginex.registerEvent(RenderPass.class, event -> {
            val entity = mc.getRenderViewEntity();

            val pt = mc.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val entityX = entity.getX();
            val entityY = entity.getY();
            val entityZ = entity.getZ();

            val distance = Math.pow(placeX - entityX, 2) +
                    Math.pow(placeY - entityY, 2) +
                    Math.pow(placeZ - entityZ, 2);
            if (distance > 100 * 100) return;

            val isInside = distance <= radius * radius;
            if (!isWasInside && isInside) {
                isWasInside = true;
                new ModTransfer().send("bss:enter_place");
            } else if (isWasInside && !isInside) {
                isWasInside = false;
                new ModTransfer().send("bss:leave_place");
            }

            val x = placeX - (entityX - prevX) * pt - prevX;
            val y = placeY - (entityY - prevY) * pt - prevY;
            val z = placeZ - (entityZ - prevZ) * pt - prevZ;

            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);

            val tessellator = clientApi.tessellator();
            val bufferBuilder = tessellator.getBufferBuilder();

            bufferBuilder.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);

            for (int i = 0; i < angles * 2 + 2; i++) {
                if (cache.size() <= i) {
                    val radians = Math.toRadians(i * 360.0 / angles / 2 - 1 + 45);
                    cache.add(
                            new Triple<>(
                                    Math.sin(radians) * radius,
                                    i % 2 == 1 ? 1.0 : 0,
                                    Math.cos(radians) * radius
                                    )
                                );
                }

                val v3 = cache.get(i);

                bufferBuilder.pos(x + v3.getFirst(), y + v3.getSecond(), z + v3.getThird())
                        .color(red, green, blue, i % 2 == 1 ? 0 : 100)
                        .endVertex();
            }

            tessellator.draw();

            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableTexture2D();
            GlStateManager.enableAlpha();
        });
    }
}
