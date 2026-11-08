package dev.matswuuu.simulator.beeswarm.buff;

import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;
import org.lwjgl.opengl.GL11;

/**
 * A clock-style cooldown shade: covers the elapsed part of its box with a sector that grows clockwise
 * from 12 o'clock, so the uncovered part is the time left. The sector is clipped to the box, not to a
 * circle, so it reaches into the corners.
 */
public class ClockSweepElement extends AbstractElement<ClockSweepElement> {

    /**
     * The corners of the box, as angles clockwise from 12 o'clock. Between two of them the sector's
     * edge runs along one side of the box, so these are the only points it needs besides its ends.
     */
    private static final double[] CORNERS = {
            Math.PI / 4, 3 * Math.PI / 4, 5 * Math.PI / 4, 7 * Math.PI / 4
    };

    private static final Color DEFAULT_COLOR = new Color(0, 0, 0, 0.55);

    /**
     * The part of the time left, from 0 to 1; 1 draws nothing.
     */
    private double progress = 1;

    public ClockSweepElement() {
        setColor(DEFAULT_COLOR);
    }

    public ClockSweepElement setProgress(double progress) {
        this.progress = Math.min(Math.max(progress, 0), 1);
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        V3 size = getSize();
        double elapsed = 1 - progress;
        double alpha = getAbsoluteAlpha();
        if (size == null || size.getX() <= 0 || size.getY() <= 0 || elapsed <= 0 || alpha <= 0) return;

        double halfX = size.getX() / 2;
        double halfY = size.getY() / 2;
        double end = 2 * Math.PI * elapsed;

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();

        int red = color.getIntR();
        int green = color.getIntG();
        int blue = color.getIntB();
        int intAlpha = (int) (color.getIntAlpha() * alpha);

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(halfX, halfY, 0).color(red, green, blue, intAlpha).endVertex();
        addEdgeVertex(buffer, 0, halfX, halfY, red, green, blue, intAlpha);
        for (double corner : CORNERS) {
            if (corner >= end) break;
            addEdgeVertex(buffer, corner, halfX, halfY, red, green, blue, intAlpha);
        }
        addEdgeVertex(buffer, end, halfX, halfY, red, green, blue, intAlpha);
        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
    }

    /**
     * Adds the point where the ray from the centre at the angle, clockwise from 12 o'clock, leaves
     * the box.
     */
    private static void addEdgeVertex(BufferBuilder buffer, double angle, double halfX, double halfY,
                                      int red, int green, int blue, int alpha) {
        double dx = Math.sin(angle);
        double dy = -Math.cos(angle);
        double scale = Math.min(
                Math.abs(dx) < 1e-9 ? Double.MAX_VALUE : halfX / Math.abs(dx),
                Math.abs(dy) < 1e-9 ? Double.MAX_VALUE : halfY / Math.abs(dy)
        );
        buffer.pos(halfX + dx * scale, halfY + dy * scale, 0).color(red, green, blue, alpha).endVertex();
    }

}
