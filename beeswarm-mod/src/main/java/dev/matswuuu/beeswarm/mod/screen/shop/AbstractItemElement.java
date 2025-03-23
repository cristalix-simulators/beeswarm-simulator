package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.CarvedRectangleBuilder;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AbstractItemElement extends VerticalLayout {

    String name;
    Map<String, Long> itemPrice = new HashMap<>();
    long honeyPrice;
    long basicAmount = 1;

    Button buyButton = new Button(ButtonColor.GREEN);
    HorizontalLayout itemLayout = new HorizontalLayout();

    boolean limitReached;
    boolean canPurchase;
    boolean canEquip;
    boolean alreadyEquipped;

    /**
     * @apiNote Ну, может быть, когда-нибудь, в далеком будущем текст
     * избавится от солей и будет нормально работать. Но пока,
     * на момент 2025 года 22 марта 4 утра по ВДК и версии
     * Enginex (4.9.3) все херово, поэтому костыль
     * @return Какой должен быть текст при включенном upper case, bold, auto skip
     */
    public String getLocalizedName() {
        val i18n = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
        val formatted = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(i18n);
        return Arrays.stream(formatted.split(" ")).map(s -> "§l" + s).collect(Collectors.joining(" "));
    }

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

        buyButton.setText(text)
                .setSize(new V3(166, 38 + buyButton.getTextElement().getLines().length * 12 - 12))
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

    public AbstractItemElement setCanEquip(boolean state) {
        this.canEquip = state;
        updateButton();
        return this;
    }

    public AbstractItemElement setHoneyPrice(long honeyPrice) {
        this.honeyPrice = honeyPrice;
        updateButton();
        return this;
    }

}
