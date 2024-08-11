package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.renderer.CarvedRectangleRender;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class OutlinedCarved extends AbstractCarvedRectangle<OutlinedCarved> {

    double outlineY;
    Color secondOutlineColor = Palette.WHITE;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    Mask outlineMask;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    Mask mask;

    public OutlinedCarved(double carveSize, double outline, double outlineY) {
        super(carveSize, outline);

        outlineMask = new Mask()
                .setOutlineColor(Palette.RED)
                .setSize(size)
                .setOriginAndAlign(Relative.BOTTOM);

        mask = new Mask()
                .setSize(new V3(getSize().getX(), outlineY))
                .addChild(outlineMask);

        addChild(mask);
    }

    public OutlinedCarved(double carveSize) {
        this(carveSize, 2, 10);
    }

    public OutlinedCarved() {
        this(4);
    }

    @Override
    public OutlinedCarved setSize(V3 size) {
        this.size = size;
        mask.setSizeX(size.getX());
        return this;
    }

    public OutlinedCarved setOutlineY(double outlineY) {
        this.outlineY = outlineY;
        outlineMask.setSizeY(outlineY);
        return this;
    }

}
