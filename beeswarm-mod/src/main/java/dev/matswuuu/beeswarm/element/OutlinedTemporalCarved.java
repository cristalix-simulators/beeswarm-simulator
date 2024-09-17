package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.experimental.SuperBuilder;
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

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class OutlinedTemporalCarved extends TemporalCarved {

    Color secondOutlineColor = Palette.WHITE;

    public OutlinedTemporalCarved(double carveSize, double outline) {
        setCarveSize(carveSize);
        setOutline(outline);
    }

    public OutlinedTemporalCarved(double carveSize) {
        this(4, 2);
    }

    public OutlinedTemporalCarved() {
        this(4);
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
    }

}
