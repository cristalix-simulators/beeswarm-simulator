package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.CarvedRectangleBuilder;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Map;
import java.util.Set;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
@AllArgsConstructor
public class AbstractItemElement extends CarvedRectangleBuilder {

    final String name;
    final String localizedName;
    final Map<String, Long> itemPrice;

    long honeyPrice;
    @Builder.Default
    long basicAmount = 1;

    @Setter
    boolean limitReached;
    boolean canPurchase;
    boolean canEquip;
    @Setter
    boolean alreadyEquipped;

    protected void updateButton() {
        String text;
        if (alreadyEquipped) text = I18N.BEESWARM_SHOP_ITEM_ALREADY_EQUIPPED;
        else if (canEquip) text = I18N.BEESWARM_SHOP_BUTTON_EQUIP;
        else if (limitReached) text = I18N.BEESWARM_SHOP_BUTTON_LIMIT_REACHED;
        else text = I18N.BEESWARM_SHOP_BUTTON_BUY;

        boolean active;
        if (alreadyEquipped) active = false;
        else if (limitReached && canEquip) active = true;
        else if (limitReached) active = false;
        else active = canPurchase;

        val button = getElementById("equip-buy-button", Button.class);
        button.setText(text)
                .setSize(new V3(166, 38 + button.getTextElement().getLines().length * 12 - 12))
                .setActive(active);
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

    public void setHoneyPrice(long honeyPrice) {
        this.honeyPrice = honeyPrice;
        updateButton();
    }

    public abstract static class AbstractItemElementBuilder
            <C extends AbstractItemElement, B extends AbstractItemElementBuilder<C, B>>
            extends CarvedRectangleBuilder.CarvedRectangleBuilderBuilder<C, B> {

        public B name(String name) {
            this.name = name;
            this.localizedName = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
            return self();
        }

    }

}
