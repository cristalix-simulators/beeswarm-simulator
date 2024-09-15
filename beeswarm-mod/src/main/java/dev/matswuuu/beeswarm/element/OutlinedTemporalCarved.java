package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.render.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.math.V3;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.renderer.CarvedRectangleRender;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MathUtil;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class OutlinedTemporalCarved extends CarvedRectangle {

    double start;
    double end;
    double progress = 1;
    Color secondOutlineColor = Palette.WHITE;

    public OutlinedTemporalCarved(double carveSize, double outline) {
        super(carveSize, outline);
    }

    public OutlinedTemporalCarved(double carveSize) {
        this(carveSize, 2);
    }

    public OutlinedTemporalCarved() {
        this(4);
    }

    public boolean isEnded() {
        return progress == 0;
    }

    public void setTime(long start, long end) {
        this.start = start;
        this.end = end;
        this.progress = 1;
    }

    public void setDuration(double duration) {
        val current = System.currentTimeMillis();
        setTime(current, (long) (current + duration));
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);
        if (progress == 0) return;

        val size2 = size.subtract(4, 4, 4);

        GlStateManager.enableStencil();
        GlStateManager.stencilMask(255);
        GlStateManager.clearStencil(0);
        GlStateManager.clear(1024);
        GlStateManager.stencilFunc(519, 1, -1);
        GlStateManager.stencilOp(7681, 7681, 7681);
        GlStateManager.colorMask(false, false, false, false);
        GlStateManager.pushMatrix();
        GlStateManager.translate(2, 2, 0);
        CarvedRectangleRender.draw(size2, color, carveSize, carveCorners, 0, null);
        GlStateManager.popMatrix();
        val sizeY = size.getY() * (1 - progress);
        SimpleDrawer.drawRect(0, 0, size.getX(), sizeY);
        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.stencilFunc(517, 1, -1);
        GlStateManager.stencilOp(7680, 7680, 7680);
        CarvedRectangleRender.draw(size, secondOutlineColor, carveSize, carveCorners, 0, null);
        GlStateManager.disableStencil();
        GlStateManager.stencilMask(0);

        val current = System.currentTimeMillis();
        val dif1 = end - start;
        val dif2 = end - (double) current;
        val needProgress = Math.min(Math.max(dif2 / dif1, 0), 1);
        progress = MathUtil.lerp(progress, needProgress, 0.45 * partialTicks);
    }

}
