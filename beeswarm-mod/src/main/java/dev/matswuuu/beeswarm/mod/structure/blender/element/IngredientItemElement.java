package dev.matswuuu.beeswarm.mod.structure.blender.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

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

        val image = new Image(itemName)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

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
