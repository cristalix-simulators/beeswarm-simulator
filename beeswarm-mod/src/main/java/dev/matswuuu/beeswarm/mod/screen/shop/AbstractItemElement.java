package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.carved.AbstractCarvedRectangle;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AbstractItemElement extends VerticalLayout {

    String name;
    Map<String, Long> itemPrice = new HashMap<>();
    long honeyPrice;
    long basicAmount = 1;
    long selected = basicAmount;

    Button buyButton = new Button(ButtonColor.GREEN);
    HorizontalLayout itemLayout = new HorizontalLayout();

    boolean limitReached;
    boolean canPurchase;
    boolean canEquip;
    boolean alreadyEquipped;

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

    protected void updateButton() {
        String text;
        if (alreadyEquipped) text = I18N.BEESWARM_SHOP_ITEM_ALREADY_EQUIPPED;
        else if (canEquip) text = I18N.BEESWARM_SHOP_BUTTON_EQUIP;
        else if (limitReached) text = I18N.BEESWARM_SHOP_BUTTON_LIMIT_REACHED;
        else if (honeyPrice > 0) text = I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR,
                NumberFormatter.formatNumber(honeyPrice * selected));
        else text = I18N.BEESWARM_SHOP_BUTTON_BUY;

        boolean active;
        if (alreadyEquipped) active = false;
        else if (limitReached && canEquip) active = true;
        else if (limitReached) active = false;
        else active = canPurchase;

        buyButton.setText(text)
                .setActive(active);

        val textElement = buyButton.getTextElement();
        val x = Math.min(202, 32 + textElement.getSize().getX());
        buyButton.setSize(new V3(x, 38 + (textElement.getLines().length - 1) * 12));
    }

    public void setCanPurchase(Set<String> missingItems,
                               boolean isEnoughHoney) {
        this.canPurchase = missingItems.isEmpty() && isEnoughHoney;

        for (val itemName : itemPrice.keySet()) {
            val outlineColor = missingItems.contains(itemName) ?
                    Palette.RED_LIGHT_62 : Palette.GREEN_LIGHT_62;
            getElementById(itemName + "-carved", AbstractCarvedRectangle.class)
                    .setOutlineColor(outlineColor);
        }

        updateButton();

        String tooltipText = null;
        if (!missingItems.isEmpty() && !isEnoughHoney) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY_AND_ITEMS;
        } else if (!missingItems.isEmpty()) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_ITEMS;
        } else if (!isEnoughHoney) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY;
        }

        TooltipData tooltip = tooltipText == null ? null :
                TooltipData.builder().linesArray(tooltipText).build();
        buyButton.setTooltip(tooltip);
    }

    public AbstractItemElement setCanEquip(boolean canEquip) {
        this.canEquip = canEquip;
        updateButton();
        return this;
    }

    public AbstractItemElement setHoneyPrice(long honeyPrice) {
        this.honeyPrice = honeyPrice;
        updateButton();
        return this;
    }

}
