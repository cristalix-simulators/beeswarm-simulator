package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.element.AbstractTooltip;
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
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

public class ItemTooltip extends AbstractTooltip {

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

        panel.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);
        PostOverlay.add(panel);

        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;
        nameCarved.setSize(new V3(x, 48));
        panel.setSize(new V3(x, 48 + 10 + layout.getSize().getY() + 18 + (hasCharacteristics ? 18 : 0)));
    }

}
