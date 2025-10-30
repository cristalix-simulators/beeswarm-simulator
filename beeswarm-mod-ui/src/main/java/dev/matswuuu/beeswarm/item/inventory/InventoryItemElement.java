package dev.matswuuu.beeswarm.item.inventory;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.rare.Rarifiable;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItemElement<T extends AbstractItem & Inventoriable> extends Button {

    Text amountText;

    @NonFinal
    T item;

    public InventoryItemElement(T item) {
        this.item = item;

        amountText = NumberTextFormatter.newText()
                .setOriginAndAlign(Relative.CENTER);
        update(item);

        val textRectangle = new CarvedRectangle()
                .setOutline(0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val image = new Image()
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);
        ImageUtil.setTexture(image, item.getTexture());

        setId(item.getName());
        setActive(false);
        setButtonColor(ButtonColor.GREY_62);
        setOriginAndAlign(Relative.TOP);
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        if (item instanceof Rarifiable) {
            val rarifiable = (Rarifiable) item;
            setOutlineGradientColor(getRarityColor(rarifiable._getRarity()));
            setOutlineGradientHeight(0.4);
        }

        registerEvents();
    }

    private static Color getRarityColor(Rarity rarity) {
        switch (rarity) {
            case UNCOMMON:
                return Palette.GREEN_LIGHT;
            case RARE:
                return Palette.BLUE;
            case EPIC:
                return Palette.PURPLE_LIGHT;
            case LEGENDARY:
                return Palette.YELLOW_LIGHT;
            default:
                return null;
        }
    }

    private void registerEvents() {
        registerEvent(HoverEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            if (isHover) smoothChangeColor(buttonColor.getHoverColor(), 0.15);
            else smoothChangeColor(buttonColor.getDefaultColor(), 0.15);
        });
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(item);
            }
        });
    }

    public void update(T item) {
        this.item = item;
        amountText.setValue(String.format("num(%s)", item.getAmount()));
    }

}
