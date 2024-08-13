package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Rectangle;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class SpikeCircle extends AbstractElement<SpikeCircle> {

    long last;

    public SpikeCircle(Entity entity) {
        setPos(new V3(entity.getX(), entity.getY() + 2.01, entity.getZ()));
        setRenderSize(new V3(16, 1, 16));
        setOrigin(0.5, 0, 0.5);
        setFrustumCulling(true);
        setWorldRenderDistance(64);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        val passed = System.currentTimeMillis() - last;
        if (passed >= 3_000) last = System.currentTimeMillis();
        val radius = passed / 300F;

//        GlStateManager.disableLighting();
//        GlStateManager.disableTexture2D();
//        GlStateManager.disableAlpha();
//        GlStateManager.shadeModel(GL11.GL_SMOOTH);
//        GlStateManager.enableBlend();
//        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
//        GlStateManager.disableCull();
//        GlStateManager.depthMask(false);

//        val spikeX = pos.getX() - (entity.getX() - prevX) * partialTicks - prevX;
//        val spikeY = pos.getY() - (entity.getY() - prevY) * partialTicks - prevY;
//        val spikeZ = pos.getZ() - (entity.getZ() - prevZ) * partialTicks - prevZ;
//
//        val tessellator = Enginex.getClientApi().tessellator();
//        val bufferBuilder = tessellator.getBufferBuilder();

        Palette.RED.apply(0.86);
//        bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);

        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        GL11.glOrtho(0, 800, 0, 600, 0, 0);

        GL11.glBegin(GL11.GL_POLYGON);

        val angles = 5;
        for (int i = 0; i < angles * 2 + 2; i++) {
            val radians = Math.toRadians(i * 360D / angles / 2 - 1 + 45);
            val x = Math.sin(radians) * radius;
            val z = Math.cos(radians) * radius;

            GL11.glVertex3d(pos.getX() + x, pos.getY(), pos.getZ() + z);
//            bufferBuilder.pos(pos.getX() + x, pos.getY(), pos.getZ() + z).endVertex();
        }

//        tessellator.draw();

        GL11.glEnd();
        GL11.glFlush();

//        GlStateManager.disableBlend();
//        GlStateManager.depthMask(true);
//        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
//        GlStateManager.shadeModel(GL11.GL_FLAT);
//        GlStateManager.enableTexture2D();
//        GlStateManager.enableAlpha();
    }

}
