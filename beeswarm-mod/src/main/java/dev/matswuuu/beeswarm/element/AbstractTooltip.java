package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.event.render.ItemTooltipRender;
import dev.xdark.clientapi.event.render.TooltipRender;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.math.V3;

public abstract class AbstractTooltip extends CarvedRectangle {

    public AbstractTooltip() {
        registerEvent(PreRenderEvent.class, event -> GlStateManager.disableLighting());
        registerEvent(PostRenderEvent.class, event -> setEnabled(false));

        Enginex.registerEvent(ItemTooltipRender.class, event -> {
            val survival = !Enginex.getPlayer().isCreative();
            event.setCancelled(survival);
            if (survival) render();
        });
        Enginex.registerEvent(TooltipRender.class, event -> {
            val survival = !Enginex.getPlayer().isCreative();
            event.setCancelled(survival);
            if (survival) render();
        });
    }

    public void render() {
        val guiScreen = Enginex.getCurrentScreen();
        if (guiScreen == null) setScale(0.74);
        else setScale(guiScreen.getScale().multiply(2));

        setPos(GLUtils.getMousePos().multiply(2).add(getScale().multiply(new V3(24, -24))));

        var pos = getPos();
        val size = getSize().multiply(getScale());

        val overlay = PostOverlay.get();
        if (pos.getX() + size.getX() + 8 > overlay.getSize().getX())
            pos = pos.subtract(size.getX() + 48 * getScale().getX(), 0, 0);

        val maxPos = overlay.getSize().subtract(size).subtract(8, 8, 0);
        setPosX(Math.max(Math.min(pos.getX(), maxPos.getX()), 8))
                .setPosY(Math.max(Math.min(pos.getY(), maxPos.getY()), 8))
                .setEnabled(true);
    }

}
