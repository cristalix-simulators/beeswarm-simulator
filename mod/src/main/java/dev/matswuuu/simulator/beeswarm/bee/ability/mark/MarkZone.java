package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.xdark.clientapi.entity.FakeEntityArmorStand;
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
import gg.cristalix.enginex.math.boundingbox.AxisAlignedBB;
import lombok.Getter;
import org.lwjgl.opengl.GL11;

/**
 * One mark drawn as a pulsing regular polygon outline on the ground, plus the armor stand that
 * carries its model.
 *
 * <p>The outline pulses in brightness around the {@link #setColor(Color) color} it is given.
 */
public class MarkZone extends AbstractElement<MarkZone> {

    private static final double PULSE_SECONDS = 0.5;
    private static final double PULSE_BRIGHTNESS = 0.3;
    private static final float LINE_WIDTH = 1.5F;

    @Getter
    private final FakeEntityArmorStand entity;
    /**
     * The epoch millis the mark disappears at.
     */
    @Getter
    private final long removeTime;
    @Getter
    private final AxisAlignedBB area;
    private final int angles;

    private Color currentColor = Palette.WHITE;
    private boolean removed;

    /**
     * @param pos    the middle of the bottom of the mark
     * @param angles how many corners the outline has
     */
    public MarkZone(FakeEntityArmorStand entity, long removeTime, V3 pos, double size, double height, int angles) {
        this.entity = entity;
        this.removeTime = removeTime;
        this.angles = angles;

        double halfSize = size / 2;
        this.area = new AxisAlignedBB(
                pos.getX() - halfSize, pos.getY(), pos.getZ() - halfSize,
                pos.getX() + halfSize, pos.getY() + height, pos.getZ() + halfSize
        );

        setOrigin(new V3(0.5, 0, 0.5));
        setColor(Palette.WHITE);
        setSize(new V3(size, height, size));
        setPos(pos);
        animateIn();
    }

    /**
     * Stops the pulse, so the animation chain lets go of the mark.
     */
    public void markRemoved() {
        removed = true;
    }

    private void animateOut() {
        if (removed) return;

        Animation.play(this, "pulse", PULSE_SECONDS, EasingFunc.EASE_OUT_QUAD,
                (element, progress) -> applyBrightness(1 + PULSE_BRIGHTNESS * progress)
        ).onComplete(element -> animateIn());
    }

    private void animateIn() {
        if (removed) return;

        Animation.play(this, "pulse", PULSE_SECONDS, EasingFunc.EASE_OUT_QUAD,
                (element, progress) -> applyBrightness(1 + PULSE_BRIGHTNESS - PULSE_BRIGHTNESS * progress)
        ).onComplete(element -> animateOut());
    }

    private void applyBrightness(double brightness) {
        currentColor = new Color(
                color.getR() * brightness,
                color.getG() * brightness,
                color.getB() * brightness
        );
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
        GL11.glLineWidth(LINE_WIDTH * 16);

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
