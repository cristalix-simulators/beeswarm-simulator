package dev.matswuuu.beeswarm.screen.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.element.CarvedRectangleBuilder;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.Map;
import java.util.Set;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@AllArgsConstructor
public class AbstractItemElement extends CarvedRectangleBuilder {

    String name;
    String localizedName;
    long honeyPrice;
    Map<String, Long> itemPrice;

    @Setter
    @NonFinal
    boolean limitReached;
    @NonFinal
    boolean canPurchase;
    @NonFinal
    boolean canEquip;

    private void updateButton() {
        String text;
        if (canEquip) text = I18N.BEESWARM_SHOP_BUTTON_EQUIP;
        else if (limitReached) text = I18N.BEESWARM_SHOP_BUTTON_LIMIT_REACHED;
        else text = I18N.BEESWARM_SHOP_BUTTON_BUY;

        boolean active;
        if (limitReached && canEquip) active = true;
        else if (limitReached) active = false;
        else active = canPurchase;

        val button = getElementById("equip-buy-button", Button.class);
        button.setText(text)
                .setSize(new V3(166, 38 + button.getText().getLines().length * 12 - 12))
                .setActive(active);
    }

    public void setCanPurchase(boolean state, Set<String> missingItems,
                               boolean isEnoughHoney) {
        this.canPurchase = state;

        for (var itemName : itemPrice.keySet()) {
            val outlineColor = missingItems.contains(itemName) ? Palette.RED_LIGHT : Palette.GREEN_LIGHT;
            getElementById(itemName + "-carved", AbstractCarvedRectangle.class)
                    .setOutlineColor(outlineColor.alpha(0.62));
        }

        val text = isEnoughHoney ?
                Utils.formatNumber(honeyPrice) + " \uE32C" :
                "§c" + Utils.formatNumber(honeyPrice) + " §r\uE32C";
        getElementById("price-text", Text.class).setValue(text);
        updateButton();

        String tooltipText = null;
        if (!missingItems.isEmpty() && !isEnoughHoney)
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY_AND_ITEMS;
        else if (!missingItems.isEmpty())
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_ITEMS;
        else if (!isEnoughHoney)
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY;

        TooltipData tooltip = tooltipText == null ? null :
                TooltipData.builder().linesArray(tooltipText).build();
        getElementById("equip-buy-button").setTooltip(tooltip);
    }

    public void setCanEquip(boolean state) {
        this.canEquip = state;
        updateButton();
    }

}
