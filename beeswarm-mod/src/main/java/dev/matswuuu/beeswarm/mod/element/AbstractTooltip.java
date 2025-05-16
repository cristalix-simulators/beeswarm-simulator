package dev.matswuuu.beeswarm.mod.element;

import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractTooltip extends CarvedRectangle {

    RenderState renderState = RenderState.ALWAYS;

    public AbstractTooltip() {
        registerEvent(PreRenderEvent.class, event -> GlStateManager.disableLighting());
        registerEvent(PostRenderEvent.class, event -> setEnabled(false));
    }

    public void render() {
        val guiScreen = Enginex.getCurrentScreen();
        if (guiScreen == null && renderState == RenderState.SCREEN) return;
        else if (guiScreen != null && renderState == RenderState.OVERLAY) return;

        if (guiScreen == null) setScale(0.74);
        else setScale(guiScreen.getScale().multiply(2));

        setPos(GLUtils.getMousePos().multiply(2).add(scale.multiply(new V3(24, -24))));

        val size = getSize().multiply(scale);
        val overlaySize = PostOverlay.get().getSize();

        if (pos.getX() + size.getX() + 8 > overlaySize.getX())
            pos = pos.subtract(size.getX() + 48 * getScale().getX(), 0, 0);

        val maxPos = overlaySize.subtract(size).subtract(8, 8, 0);
        setPosX(Math.max(Math.min(pos.getX(), maxPos.getX()), 8))
                .setPosY(Math.max(Math.min(pos.getY(), maxPos.getY()), 8))
                .setEnabled(true);
    }

    public enum RenderState {
        ALWAYS,
        SCREEN,
        OVERLAY
    }

}
