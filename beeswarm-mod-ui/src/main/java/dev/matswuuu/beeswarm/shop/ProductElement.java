package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.payload.shop.BuyProductPayload;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.carved.AbstractCarvedRectangle;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class ProductElement extends VerticalLayout {

    long amountSelected;

    Button buyButton = new Button(ButtonColor.GREEN);
    HorizontalLayout itemLayout = new HorizontalLayout();

    boolean equipped;

    // Cache
    ShopProduct product;
    Map<String, AbstractItem> playerItems;
    double playerHoney;
    boolean limitReached;

    public ProductElement(String shopName, ShopProduct product) {
        this.product = product;
        this.amountSelected = product.getBasicAmount();

        buyButton.registerEvent(ButtonActionEvent.class, event -> {
            val payload = new BuyProductPayload(shopName, product.getItemName(), amountSelected);
            MessageService.get().sendJson(MessageChannel.SHOP_BUY, payload);
            buyButton.setActive(false);
        });
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, product.getItemName());
    }

    public void update(ShopProduct product,
                       Map<String, AbstractItem> playerItems,
                       double playerHoney,
                       boolean limitReached) {
        this.product = product;
        this.playerItems = playerItems;
        this.playerHoney = playerHoney;
        this.limitReached = limitReached;

        val honeyPrice = getHoneyPrice();
        val missingItems = getMissingItems(playerItems);
        val enoughItems = missingItems.isEmpty();
        val enoughHoney = playerHoney >= honeyPrice;

        // Update items outline
        for (val itemName : product.getItemPrice().keySet()) {
            val outlineColor = missingItems.contains(itemName) ?
                    Palette.RED_LIGHT_62 : Palette.GREEN_LIGHT_62;
            getElementById(itemName + "-carved", AbstractCarvedRectangle.class)
                    .setOutlineColor(outlineColor);
        }

        // Update button text and size
        String text;
        if (equipped) {
            text = I18N.BEESWARM_SHOP_ITEM_ALREADY_EQUIPPED;
        } else if (limitReached) {
            text = I18N.BEESWARM_SHOP_BUTTON_LIMIT_REACHED;
        } else if (honeyPrice > 0) {
            text = I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR,
                    NumberFormatter.formatNumber(honeyPrice));
        } else {
            text = I18N.BEESWARM_SHOP_BUTTON_BUY;
        }
        val textElement = buyButton.getTextElement();
        textElement.setValue(text);
        val x = Math.min(202, 32 + textElement.getSize().getX());
        buyButton.setSize(new V3(x, 38 + (textElement.getLines().length - 1) * 12));

        // Update button state
        boolean active;
        if (equipped) {
            active = false;
        } else if (limitReached) {
            active = false;
        } else {
            active = enoughItems && enoughHoney;
        }
        buyButton.setActive(active);

        // Update button tooltip
        String tooltipText = null;
        if (!enoughItems && !enoughHoney) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY_AND_ITEMS;
        } else if (!enoughItems) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_ITEMS;
        } else if (!enoughHoney) {
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY;
        }
        buyButton.setTooltip(tooltipText);
    }

    public void update() {
        update(product, playerItems, playerHoney, limitReached);
    }

    public long getHoneyPrice() {
        return product.getHoneyPrice() * amountSelected;
    }

    public Set<String> getMissingItems(Map<String, AbstractItem> playerItems) {
        return product.getItemPrice().entrySet().stream()
                .filter(e -> {
                    val itemName = e.getKey();
                    return !playerItems.containsKey(itemName) ||
                            playerItems.get(itemName).getAmount() < e.getValue() * amountSelected;
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

}
