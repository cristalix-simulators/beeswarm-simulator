package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.xdark.clientapi.event.render.ItemTooltipRender;
import dev.xdark.clientapi.event.render.TooltipRender;
import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.renderer.CustomTooltip;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemTooltip {

    CarvedRectangle panel;

    public ItemTooltip(String localizedName, List<String> characteristics, String description) {
        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nameCarved = new CarvedRectangle()
                .setColor(Palette.GREY_MIDDLE)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        val hasCharacteristics = !characteristics.isEmpty();
        val characteristicsLayout = new VerticalLayout(8)
                .setPos(new V3(0, 8))
                .setEnabled(hasCharacteristics);
        for (var s : characteristics) {
            val text = new Text(s).setScale(1.16);
            characteristicsLayout.addChild(text);
        }

        val descriptionText = new Text(description).setAutoSkip(280);
        if (hasCharacteristics) descriptionText.setPos(new V3(0, 20));

        val layout = new VerticalLayout(8)
                .setPos(new V3(14, 58))
                .addChild(characteristicsLayout, descriptionText);

        panel = new CarvedRectangle()
                .setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);
        PostOverlay.add(panel);

        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;
        nameCarved.setSize(new V3(x, 48));
        panel.setSize(new V3(x, 48 + 10 + layout.getSize().getY() + 18 + (hasCharacteristics ? 18 : 0)));

        panel.registerEvent(PreRenderEvent.class, event -> GlStateManager.disableLighting());
        panel.registerEvent(PostRenderEvent.class, event -> panel.setEnabled(false));

        Enginex.registerEvent(ItemTooltipRender.class, event -> {
            event.setCancelled(true);
            render();
        });
        Enginex.registerEvent(TooltipRender.class, event -> {
            event.setCancelled(true);
            render();
        });
    }

    public void render() {
        val guiScreen = Enginex.getCurrentScreen();
        if (guiScreen == null) panel.setScale(0.74);
        else panel.setScale(guiScreen.getScale().multiply(2));

        panel.setPos(GLUtils.getMousePos().multiply(2).add(panel.getScale().multiply(new V3(24, -24))));

        var pos = panel.getPos();
        val size = panel.getSize().multiply(panel.getScale());

        val overlay = PostOverlay.get();
        if (pos.getX() + size.getX() + 8 > overlay.getSize().getX())
            pos = pos.subtract(size.getX() + 48 * panel.getScale().getX(), 0, 0);

        val maxPos = overlay.getSize().subtract(size).subtract(8, 8, 0);
        panel.setPosX(Math.max(Math.min(pos.getX(), maxPos.getX()), 8))
                .setPosY(Math.max(Math.min(pos.getY(), maxPos.getY()), 8))
                .setEnabled(true);
    }

}
