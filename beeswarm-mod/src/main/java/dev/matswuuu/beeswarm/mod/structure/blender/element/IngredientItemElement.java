package dev.matswuuu.beeswarm.mod.structure.blender.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IngredientItemElement extends Button {

    Text itemAmountText;
    long inventoryAmount;
    long required;

    public IngredientItemElement(String itemName, long inventoryAmount, long required) {
        this.inventoryAmount = inventoryAmount;
        this.required = required;

        itemAmountText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        itemAmountText.addFormatter(NumberTextFormatter.numberFormatter(itemAmountText));

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemAmountText);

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
        setTooltip(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));

        setAmount(1);
    }

    public void setAmount(long amount) {
        itemAmountText.setValue(String.format(
                "num(%s)/num(%s)", inventoryAmount, required * amount));
    }

}
