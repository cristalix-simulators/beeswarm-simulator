package dev.matswuuu.beeswarm.shop.single;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.element.AmountInput;
import dev.matswuuu.beeswarm.element.event.AmountInputUpdateEvent;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.payload.shop.BuyProductPayload;
import dev.matswuuu.beeswarm.shop.ProductElement;
import dev.matswuuu.beeswarm.shop.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import gg.cristalix.enginex.element.input.Input;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class SingleProductElement extends ProductElement {

    Input amountInput;

    long total;

    public SingleProductElement(String shopName, ShopProduct product) {
        super(product);

        val nameText = new Text(getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setAutoSkip(200)
                .setOriginAndAlign(Relative.CENTER);
        val nameLayout = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(14)
                .setOutlineColor(new Color("#FFA900"))
                .setOrigin(Relative.TOP)
                .addChild(nameText);

        val basicAmount = product.getBasicAmount();
        val basicAmountText = new Text(String.valueOf(basicAmount))
                .setScale(1.32)
                .setPos(new V3(-8, -8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setEnabled(basicAmount > 1);
        val itemImage = new Image()
                .setSize(new V3(160, 160))
                .addChild(basicAmountText);
        ImageUtil.setTexture(itemImage, product.getTexture());

        val characteristics = product.getCharacteristics();
        val characteristicsLayout = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(new V3(24, 14))
                .setSpacing(14)
                .setOutlineColor(new Color("#FFA900"))
                .setEnabled(!characteristics.isEmpty());
        for (val characteristic : characteristics) {
            val text = new Text(characteristic);
            text.addFormatter(NumberTextFormatter.numberFormatter(text));
            characteristicsLayout.addChild(text);
        }

        amountInput = new AmountInput()
                .setButtonDefaultColor(new Color("#7E2D00"))
                .setButtonHoverColor(new Color("#D69100"))
                .setMin(product.getBasicAmount())
                .setStep(product.getBasicAmount())
                .setMaxLength(12)
                .setPlaceholder(I18N.BEESWARM_ELEMENT_SCREEN_SHOP_SINGLE_AMOUNT)
                .setSizeX(340 - (10 + 14) * 2 - 38 * 2)
                .setColor(new Color("#7E2D00"))
                .setFocusedOutlineColor(new Color("#D69100"))
                .setEnabled(!product.isDisposable());
        amountInput.registerEvent(AmountInputUpdateEvent.class, event -> {
            amountSelected = event.getAmount();
            update();
        });

        val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_SMALL_REQUIRED_ITEMS_FOR_PURCHASE);
        itemLayout.setSpacing(8);
        for (val e : product.getItemPrice().entrySet()) {
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
        }
        val itemContainer = new SizedVerticalLayout()
                .setMinSize(new V3(340, 0))
                .setInset(new V3(24, 0))
                .setSpacing(8)
                .addChild(itemsForPurchaseText, itemLayout)
                .setEnabled(itemLayout.getChildCount() > 0);

        buyButton.registerEvent(ButtonActionEvent.class, event -> {
            val payload = new BuyProductPayload(shopName, product.getItemName(), amountSelected);
            MessageService.get().sendJson(MessageChannel.SHOP_BUY, payload);
            buyButton.setActive(false);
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

}
