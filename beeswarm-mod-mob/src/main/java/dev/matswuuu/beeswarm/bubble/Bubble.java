package dev.matswuuu.beeswarm.bubble;

import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import dev.xdark.clientapi.opengl.GlStateManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.lwjgl.opengl.GL11;

import static org.lwjgl.opengl.GL11.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bubble extends AbstractElement<Bubble> {

    long removeTime;

    @NonFinal
    float radius = 16;

    public Bubble(V3 pos, long removeTime) {
        this.removeTime = removeTime;

        setPos(pos);
        setColor(Palette.BLUE_LIGHT_28);
        setOrigin(new V3(0.5, 0.5, 0.5));
    }

    @Override
    public void render(double v, double v1, double v2) {
        GlStateManager.disableTexture2D();
        GlStateManager.pushMatrix();
        GlStateManager.rotate(90, 1, 0, 0);

        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(1, 1);

        color.apply(getAbsoluteAlpha());
        GeodesicDome.draw(radius);

        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

}
