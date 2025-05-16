package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.Container;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class SingleItemElement extends AbstractItemElement {

    List<Stat> stats = new ArrayList<>();
    boolean disposable;

    Input amountInput;

    long total;

    public void init() {
        val nameText = new Text(getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setAutoSkip(200)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameLayout = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(14)
                .setOutlineColor(new Color("#FFA900"))
                .setOrigin(Relative.TOP)
                .addChild(nameText);

        val basicAmountText = new Text(String.valueOf(basicAmount))
                .setScale(1.32)
                .setPos(new V3(-8, -8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        basicAmountText.setEnabled(basicAmount > 1);
        val itemImage = new Image(name)
                .setSize(new V3(160, 160))
                .addChild(basicAmountText);

        val characteristicsLayout = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(new V3(24, 14))
                .setSpacing(14)
                .setOutlineColor(new Color("#FFA900"))
                .setEnabled(!stats.isEmpty());
        for (val stat : stats) {
            val textElement = new Text(stat.getI18n());
            textElement.addFormatter(NumberTextFormatter.numberFormatter(textElement));
            characteristicsLayout.addChild(textElement);
        }

        amountInput = new Input()
                .setFilter(Input.NUMBERS_FILTER)
                .setLimit(12)
                .setPlaceHolder(I18N.BEESWARM_ELEMENT_SCREEN_SHOP_SINGLE_AMOUNT)
                .setText(String.valueOf(1))
                .setSizeX(340 - (10 + 14) * 2)
                .setColor(new Color("#7E2D00"))
                .setSelectOutlineColor(new Color("#D69100"))
                .setEnabled(!disposable);
        amountInput.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            if (text.startsWith("0")) event.setText(String.valueOf(basicAmount));

            selected = text.isEmpty() ? 0 : Long.parseLong(text);

            if (selected > total) {
                amountInput.playFailAnimation();
                selected = total;
            }

            event.setText(selected == 0 ? "" : String.valueOf(selected));

            updateButton();
        });

        val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_SMALL_REQUIRED_ITEMS_FOR_PURCHASE);
        itemLayout.setSpacing(8);
        for (val e : itemPrice.entrySet()) {
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
        }
        val itemContainer = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(new V3(24, 0))
                .setSpacing(8)
                .addChild(itemsForPurchaseText, itemLayout)
                .setEnabled(!itemPrice.isEmpty());

        buyButton.registerEvent(ButtonActionEvent.class, event -> {
            new BuyItemEvent(name, selected).call();
            amountInput.setText(String.valueOf(basicAmount));
            Enginex.getCurrentScreen().close();
        });

        setInset(new V3(24, 10));
        setSpacing(14);
        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameLayout, itemImage, characteristicsLayout, amountInput, itemContainer, buyButton);
    }

    @Override
    public void rescale() {
        super.rescale();
        setSize(new V3(340, getSize().getY() + 14));
    }

    @Override
    protected void updateButton() {
        super.updateButton();
        if (selected == 0) buyButton.setActive(false);

        if (!itemPrice.isEmpty()) {
            for (val e : itemLayout.getChildren()) {
                val itemElement = ((ItemElement) e);
                val basicPrice = itemPrice.get(itemElement.getItemName());
                val price = basicPrice * selected;
                itemElement.updateAmount(price == 0 ? basicPrice : price);
            }
        }
    }

    public void setTotal(long total) {
        this.total = total;
        updateButton();
    }

}
