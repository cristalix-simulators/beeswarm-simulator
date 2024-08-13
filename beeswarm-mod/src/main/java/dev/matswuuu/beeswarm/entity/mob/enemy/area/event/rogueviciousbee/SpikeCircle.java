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
import ru.cristalix.enginex.renderer.SimpleDrawer;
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

        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);

        val tessellator = Enginex.getClientApi().tessellator();
        val bufferBuilder = tessellator.getBufferBuilder();

        Palette.RED.apply(0.86);
        bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);

        val angles = 5;
        for (int i = 0; i < angles * 2 + 2; i++) {
            val radians = Math.toRadians(i * 360D / angles / 2 - 1 + 45);
            val x = Math.sin(radians) * radius;
            val z = Math.cos(radians) * radius;
            bufferBuilder.pos(pos.getX() + x, pos.getY(), pos.getZ() + z).endVertex();
        }

        tessellator.draw();

        GlStateManager.depthMask(true);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }

}
