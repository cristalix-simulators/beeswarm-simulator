package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.element.shop.ItemElement;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import dev.matswuuu.beeswarm.utils.Palette2;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.event.element.SwitcherUpdateEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;
import java.util.stream.Collectors;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SmallShopItemElement extends AbstractItemElement {

    final List<Long> amounts;
    final int basicAmount;

    @Setter
    boolean limitReached;
    boolean canPurchase;
    boolean canEquip;

    long total;
    long selected;

    public SmallShopItemElement(SmallShopItemElementBuilder<?, ?> builder) {
        super(builder);
        this.amounts = builder.amounts;
        this.basicAmount = builder.basicAmount;

        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(350, 42))
                .setColor(Palette2.BROWN.alpha(0.62))
                .addChild(nameText);
        val nameCarvedY = nameCarved.getSize().getY();

        val itemImagePosY = nameCarvedY + 14;
        val itemImage = new Image(name)
                .setSize(new V3(220, 220))
                .setPosY(itemImagePosY)
                .setOriginAndAlign(Relative.TOP);

        val formattedAmounts = amounts.stream()
                .map(Utils::formatNumber)
                .collect(Collectors.toList());
        val amountSwitcher = new Switcher(formattedAmounts)
                .setId("amount-switcher")
                .setColor(Palette2.BROWN)
                .setOriginAndAlign(Relative.TOP);
        val amountInput = new Input()
                .setId("amount-input")
                .setSizeX(amountSwitcher.getSize().getX())
                .setColor(Palette2.BROWN)
                .setSelectOutlineColor(Palette2.BROWN_DARK)
                .setFilter(Input.NUMBERS_FILTER)
                .setOriginAndAlign(Relative.BOTTOM);

        amountSwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            selected = amounts.get(event.getIndex());
            amountInput.setText("");
            updateButton();
        });
        amountInput.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            if (text.startsWith("0")) amountInput.setText(String.valueOf(basicAmount));
            try {
                if (text.isEmpty()) return;

                selected = Long.parseLong(text);
                val rest = selected % basicAmount;
                if (rest != 0) selected = selected - rest;

                if (selected > total) {
                    selected = total == 0 ? 0 : total;
                    amountInput.setText(total == 0 ? "" : String.valueOf(total));
                }
            } catch (NumberFormatException e) {
                selected = Long.MAX_VALUE;
                amountInput.setText(String.valueOf(selected));
            }

            updateButton();
        });

        val amountContainerPosY = itemImagePosY + itemImage.getSize().getY() + 14;
        val amountContainer = new Container()
                .setSize(new V3(350, amountSwitcher.getSize().getY() + 14 +
                        amountInput.getSize().getY()))
                .setPos(new V3(0, amountContainerPosY))
                .setOriginAndAlign(Relative.TOP)
                .addChild(amountSwitcher, amountInput);

        val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_REQUIRED_ITEMS_FOR_PURCHASE)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val itemLayout = new HorizontalLayout(8)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        for (val e : itemPrice.entrySet())
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
        val itemContainerPosY = amountContainerPosY + amountContainer.getSize().getY() + 14;
        val itemContainer = new Container()
                .setSize(new V3(350, 64 + itemsForPurchaseText.getSize().getY() + 10))
                .setPos(new V3(14, itemContainerPosY))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(itemLayout, itemsForPurchaseText);
        itemContainer.setEnabled(!itemPrice.isEmpty());

        val button = new Button(ButtonColor.GREEN)
                .setId("equip-buy-button")
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .setActive(canEquip || canPurchase);
        button.registerEvent(MouseLeftReleaseEvent.class, event -> {
            new BuyItemEvent(name, selected).call();
            Enginex.getCurrentScreen().close();
        });

        setSizeX(nameCarved.getSize().getX());
        setSizeY(itemContainerPosY + button.getSize().getY() + 14);
        setColor(new Color("#846F679E").alpha(0.62));
        setOutlineColor(Palette2.BROWN_DARK.alpha(0.62));
        setOriginAndAlign(new V3(0.44, 0.7));
        addChild(nameCarved, itemImage, amountContainer, itemContainer, button);
    }

    @Override
    protected void updateButton() {
        super.updateButton();

        val button = getElementById("equip-buy-button", Button.class);
        if (button.isActive() && honeyPrice > 0)
            button.setSize(new V3(220, 38))
                    .setText(I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR, Utils.formatNumber(honeyPrice * selected)));
    }

    public void setTotal(long total) {
        this.total = total;

        if (total > 0) selected = basicAmount;
        updateButton();
        getElementById("amount-input", Input.class)
                .setText("")
                .setPlaceHolder(I18n.of(I18N.BEESWARM_SHOP_SMALL_INPUT_PLACEHOLDER, Utils.formatNumber(total)));
    }

}
