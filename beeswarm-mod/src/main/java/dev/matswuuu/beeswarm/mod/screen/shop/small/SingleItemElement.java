package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class SingleItemElement extends AbstractItemElement {

    List<Stat> stats = new ArrayList<>();
    boolean disposable;

    Input amountInput;

    long total;
    long selected = basicAmount;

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

        val itemImage = new Image(name)
                .setSize(new V3(160, 160));

        val characteristicsLayout = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(new V3(24, 14))
                .setSpacing(14)
                .setOutlineColor(new Color("#FFA900"))
                .setEnabled(!stats.isEmpty());
        for (val stat : stats) {
            val textElement = new NumericText(stat.getI18n());
            characteristicsLayout.addChild(textElement);
        }

        val amountInputText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_SHOP_SINGLE_AMOUNT);
        amountInput = new Input()
                .setFilter(Input.NUMBERS_FILTER)
                .setLimit(12)
                .setText(String.valueOf(basicAmount))
                .setSizeX(340 - (10 + 14) * 2)
                .setColor(new Color("#7E2D00"))
                .setSelectOutlineColor(new Color("#D69100"));
        amountInput.registerEvent(InputTextUpdateEvent.class, event -> {
            var text = event.getText();
            selected = text.startsWith("0") || text.isEmpty() ? basicAmount : Long.parseLong(text);

            if (selected < basicAmount) selected = basicAmount;
            if (selected > total) {
                selected = Math.max(1, total);
                amountInput.playFailAnimation();
            }

            updateButton();
            event.setText(String.valueOf(selected));
        });
        val inputLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(amountInputText, amountInput)
                .setEnabled(!disposable);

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
        addChild(nameLayout, itemImage, characteristicsLayout, inputLayout, itemContainer, buyButton);
    }

    @Override
    public void rescale() {
        super.rescale();
        setSize(new V3(340, getSize().getY() + 14));
    }

    @Override
    protected void updateButton() {
        super.updateButton();

        if (honeyPrice > 0) {
            buyButton.setText(I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR, NumberFormatter.formatNumber(honeyPrice * selected)));
        }

        ElementUtil.updateButtonSize(buyButton);

        if (!itemPrice.isEmpty()) {
            for (val e : itemLayout.getChilds()) {
                val itemElement = ((ItemElement) e);
                val basicPrice = itemPrice.get(itemElement.getItemName());
                val price = basicPrice * selected / basicAmount;
                itemElement.updateAmount(price == 0 ? basicPrice : price);
            }
        }
    }

    public void setTotal(long total) {
        this.total = total;
        if (total > 0) selected = basicAmount;
        updateButton();
    }

}
