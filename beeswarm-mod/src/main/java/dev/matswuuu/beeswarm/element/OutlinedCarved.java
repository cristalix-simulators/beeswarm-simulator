package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.renderer.CarvedRectangleRender;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class OutlinedCarved extends CarvedRectangle {

    double outlinePercent = 1;
    Color secondOutlineColor = Palette.WHITE;

    public OutlinedCarved(double carveSize, double outline) {
        super(carveSize, outline);

        registerEvent(PostRenderEvent.class, (event) -> {
            val point1 = new V3();
            val point2 = this.size.clone();
            val size2 = this.size.subtract(4, 4, 4);

            GlStateManager.enableStencil();
            GlStateManager.stencilMask(255);
            GlStateManager.clearStencil(0);
            GlStateManager.clear(1024);
            GlStateManager.stencilFunc(519, 1, -1);
            GlStateManager.stencilOp(7681, 7681, 7681);
            GlStateManager.colorMask(false, false, false, false);
            GlStateManager.pushMatrix();
            GlStateManager.translate(2, 2, 0);
            CarvedRectangleRender.draw(size2, this.color, this.carveSize, this.carveCorners, 0, null);
            GlStateManager.popMatrix();
            val sizeY = (point2.getY() - point1.getY()) * this.outlinePercent;
            SimpleDrawer.drawRect(point1.getX(), point1.getY(), point2.getX(), point1.getY() + sizeY);
            GlStateManager.colorMask(true, true, true, true);
            GlStateManager.stencilFunc(517, 1, -1);
            GlStateManager.stencilOp(7680, 7680, 7680);
            CarvedRectangleRender.draw(this.size, this.secondOutlineColor, this.carveSize, this.carveCorners, 0, null);
            GlStateManager.disableStencil();
            GlStateManager.stencilMask(0);
        });
    }

    public OutlinedCarved(double carveSize) {
        this(carveSize, 2);
    }

    public OutlinedCarved() {
        this(4);
    }

}
