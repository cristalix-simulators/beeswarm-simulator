package dev.matswuuu.beeswarm.mod.structure.blender.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.inventory.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;

public class CraftingItemElement extends Button {

    public CraftingItemElement(String itemName,
                               List<String> characteristics,
                               boolean canCraft) {
        val clientApi = Enginex.getClientApi();
        var localizedName = clientApi.languageManager().getCurrentLocale()
                .formatMessage(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));

        val fontRenderer = clientApi.fontRenderer();

        var width = 0;
        val chars = localizedName.toCharArray();
        for (var i = 0; i < chars.length; i++) {
            val c = chars[i];
            if (c == ' ') {
                localizedName = localizedName.substring(0, i) + "...";
                break;
            }

            val charWidth = fontRenderer.getCharWidth(c);
            if (charWidth + width > 45) {
                localizedName = localizedName.substring(0, i) + "...";
                break;
            }
            width += charWidth;
        }

        val itemNameText = new Text(localizedName)
                .setColor(canCraft ? Palette.WHITE : Palette.GREY_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemNameText);

        val image = new Image()
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);
        ImageUtil.setTexture(image, itemName);

        setId(itemName + "-item");
        setButtonColor(ButtonColor.GREY_62);
        setOriginAndAlign(Relative.TOP);
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        val tooltip = ItemTooltip.of(itemName, characteristics,
                String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName));
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) tooltip.updateTooltipPosition(GLUtils.getMousePos());
        });
    }

}
