package dev.matswuuu.beeswarm.mod.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpikeCircle extends AbstractElement<SpikeCircle> {

    long created = System.currentTimeMillis();

    public SpikeCircle(Entity entity) {
        setPos(new V3(entity.getX(), entity.getY() + 0.01, entity.getZ()));
        setRenderSize(new V3(16, 1, 16));
        setOrigin(0.5, 0, 0.5);
        setWorldRenderDistance(64);

        registerEvent(PostTickEvent.class, event -> {
            if (System.currentTimeMillis() - created >= 4_000)
                WorldContext.remove(this);
        });
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        val radius = (System.currentTimeMillis() - created) / 450F;

        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);

        val tessellator = Enginex.getTessellator();
        val bufferBuilder = Enginex.getBufferBuilder();

        Palette.RED.apply();
        bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);

        val angles = 5;
        for (int i = 0; i < angles * 2 + 2; i++) {
            val radians = Math.toRadians(i * 360D / angles / 2 - 1 + 45);
            val x = Math.sin(radians) * radius;
            val z = Math.cos(radians) * radius;
            bufferBuilder.pos(x, 0, z).endVertex();
        }

        tessellator.draw();

        GlStateManager.depthMask(true);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }

}
