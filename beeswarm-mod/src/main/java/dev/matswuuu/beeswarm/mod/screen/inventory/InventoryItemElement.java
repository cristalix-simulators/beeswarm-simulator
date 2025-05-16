package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItemElement extends Button {

    InventoryItem item;

    Text amountText;

    public InventoryItemElement(InventoryItem item) {
        this.item = item;

        amountText = new Text(String.format("num(%s)", item.getAmount()));
        amountText.setOriginAndAlign(Relative.CENTER)
                .addFormatter(NumberTextFormatter.numberFormatter(amountText));

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val name = item.getName();
        val image = new Image(name)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        setActive(false);
        setButtonColor(ButtonColor.GREY_62);
        setOriginAndAlign(Relative.TOP);
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(HoverEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            if (isHover) smoothChangeColor(buttonColor.getHoverColor(), 0.15);
            else smoothChangeColor(buttonColor.getDefaultColor(), 0.15);
        });
        val tooltip = ItemTooltip.of(item.getName(), item.getCharacteristics(), item.getDescription());
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
        registerEvent(PreTickEvent.class, event -> {
            val amount = item.getAmount();
            if (amount == -1) {
                setEnabled(false);
            } else {
                amountText.setValue(String.format("num(%s)", amount));
            }
        });
    }

}
