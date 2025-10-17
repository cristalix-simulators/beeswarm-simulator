package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuyProductModal extends GuiModal {

    MultipleProductElement productElement;

    Map<String, AbstractItem> playerItems;
    double playerHoney;
    Map<String, Boolean> limitMap;

    public BuyProductModal(AbstractGuiScreen screen) {
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                productElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                productElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    public void open(String shopName, ShopProduct product) {
        removeChild(productElement);

        this.productElement = new MultipleProductElement(shopName, product);
        val limitReached = limitMap.getOrDefault(product.getItemName(), false);
        productElement.update(product, playerItems, playerHoney, limitReached);
//        productElement.getBuyButton().registerEvent(ButtonLeftActionEvent.class, event -> close());

        addChild(productElement);
        open();
    }

    public void update(Map<String, AbstractItem> playerItems,
                       double playerHoney,
                       Map<String, Boolean> limitMap) {
        this.playerItems = playerItems;
        this.playerHoney = playerHoney;
        this.limitMap = limitMap;

        if (productElement != null) {
            val product = productElement.getProduct();
            val limitReached = limitMap.getOrDefault(product.getItemName(), false);
            productElement.update(product, playerItems, playerHoney, limitReached);
        }
    }

}
