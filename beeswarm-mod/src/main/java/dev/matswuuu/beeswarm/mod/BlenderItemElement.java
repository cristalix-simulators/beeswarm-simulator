package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class BlenderItemElement extends Button {

    public BlenderItemElement(String itemName) {
        val itemNameText = new Text(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName))
                .setOriginAndAlign(Relative.CENTER);
        itemNameText.addFormatter(text -> {
            val fontRenderer = Enginex.getClientApi().fontRenderer();

            var width = 0;
            val chars = text.toCharArray();
            for (var i = 0; i < chars.length; i++) {
                val w = fontRenderer.getCharWidth(chars[i]);
                if (w + width > 90) return text.substring(0, i) + "...";
                width += w;
            }

            return text;
        });

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemNameText);

        val image = new Image(itemName)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        setButtonColor(ButtonColor.GREY_62);
        setOriginAndAlign(Relative.TOP);
        setSize(new V3(110, 118));
        addChild(image, textRectangle);
    }

}
