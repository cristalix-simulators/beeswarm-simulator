package dev.matswuuu.beeswarm.bee.ability.mark;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.lwjgl.opengl.GL11;

@Accessors(chain = true)
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkZone extends AbstractElement<MarkZone> {

    final Entity entity;
    final long removeTime;

    @Setter
    int angles;

    Color currentColor = Palette.WHITE;
    double brightness;

    public MarkZone(Entity entity, long removeTime) {
        this.entity = entity;
        this.removeTime = removeTime;

        setOrigin(new V3(0.5, 0, 0.5));
        animateIn();
    }

    private void animateOut() {
        Animation.play(this, "play", 0.5, EasingFunc.EASE_OUT_QUAD, (element, progress) -> {
            brightness = 1 + 0.3 * progress;
            currentColor = new Color(
                    color.getR() * brightness,
                    color.getG() * brightness,
                    color.getB() * brightness
            );
        }).onComplete(element -> animateIn());
    }

    private void animateIn() {
        Animation.play(this, "play", 0.5, EasingFunc.EASE_OUT_QUAD, (element, progress) -> {
            brightness = 1.3 - 0.3 * progress;
            currentColor = new Color(
                    color.getR() * brightness,
                    color.getG() * brightness,
                    color.getB() * brightness
            );
        }).onComplete(element -> animateOut());
    }

    @Override
    public MarkZone setSize(V3 size) {
        super.setSize(size);
        setRenderSize(size.multiply(16));
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        currentColor.apply(getAbsoluteAlpha());

        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.translate(0, -0.05, 0);
        GlStateManager.doPolygonOffset(-3.0F, -3.0F);
        GlStateManager.enablePolygonOffset();

        float width = 1.5f;
        GL11.glLineWidth(width * 16);

        double radiusX = size.getX() / 2;
        double radiusZ = size.getZ() / 2;

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();

        buffer.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION);
        for (int i = 0; i < angles; i++) {
            double angle = 2 * Math.PI * i / angles;
            double x = Math.cos(angle) * radiusX;
            double z = Math.sin(angle) * radiusZ;
            buffer.pos(x * 16, 0, z * 16).endVertex();
        }
        tessellator.draw();

        Palette.WHITE.apply();
        GL11.glLineWidth(1);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.doPolygonOffset(0, 0);
        GlStateManager.disablePolygonOffset();
    }

}
