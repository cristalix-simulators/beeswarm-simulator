package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.item.modification.element.ItemElement;
import dev.matswuuu.beeswarm.shop.ProductElement;
import dev.matswuuu.beeswarm.shop.layout.SizedHorizontalLayout;
import dev.matswuuu.beeswarm.shop.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import lombok.*;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public class MultipleProductElement extends ProductElement {

    public MultipleProductElement(String shopName, ShopProduct product) {
        super(shopName, product);

        val nameText = new Text(getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameLayout = new SizedVerticalLayout()
                .setMinSize(new V3(640, 0))
                .setInset(new V3(0, 14))
                .setCarveOutlines(false, false, true, false)
                .setCarveSize(0)
                .setOutlineColor(new Color("#FFA900"))
                .setOrigin(Relative.TOP)
                .addChild(nameText);

        val descriptionLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(
                        MultipleProductElement.getCharacteristicsElement(product),
                        MultipleProductElement.getItemElement(product)
                );

        val itemImage = new Image()
                .setSize(new V3(114, 114))
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);
        ImageUtil.setTexture(itemImage, product.getTexture());

        buyButton.setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);
        buyButton.getTextElement().setAutoSkip(190);
        buyButton.registerEvent(ButtonActionEvent.class, event -> {
//            new BuyItemEvent(name).call();
//            Enginex.getCurrentScreen().close();
        });

        val itemMask = new Mask()
                .setCarveSize(0)
                .setOutlineColor(new Color("#FFA900"))
                .setCarveOutlines(false, true, false, false)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemImage, buyButton);

        var y = Math.max(itemMask.getSize().getY(), descriptionLayout.getSize().getY());
        y = Math.max(28 + 114 + 14 + 38 + 14, y);
        itemMask.setSize(new V3(230, y));
        descriptionLayout.setSizeY(y);

        val block = new SizedHorizontalLayout()
                .setMinSize(new V3(614, 0))
                .addChild(itemMask, descriptionLayout);

        setInset(new V3(0, 10));
        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameLayout, block);

        nameLayout.setSizeX(block.getSize().getX());
    }

    public static AbstractElement<?> getCharacteristicsElement(ShopProduct product) {
        val characteristics = product.getCharacteristics();
        if (characteristics.isEmpty()) {
            return new Text(I18N.BEESWARM_SHOP_LARGE_NO_BUFFS)
                    .setAutoSkip(350);
        } else {
            val statsLayout = new VerticalLayout()
                    .setSpacing(8);

            for (val characteristic : characteristics) {
                val textElement = NumberTextFormatter.newText(characteristic)
                        .setAutoSkip(330);
                statsLayout.addChild(textElement);
            }

            return statsLayout;
        }
    }

    public static AbstractElement<?> getItemElement(ShopProduct product) {
        val itemPrice = product.getItemPrice();
        if (itemPrice.isEmpty()) {
            return new Text(I18N.BEESWARM_SHOP_LARGE_NO_ITEMS_REQUIRED)
                    .setAutoSkip(350);
        } else {
            val itemLayout = new HorizontalLayout()
                    .setSpacing(8)
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            for (val e : itemPrice.entrySet()) {
                itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
            }

            val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_LARGE_REQUIRED_ITEMS_FOR_PURCHASE)
                    .setOriginAndAlign(Relative.TOP_LEFT);
            return new VerticalLayout()
                    .setSpacing(8)
                    .setOriginAndAlign(Relative.BOTTOM_LEFT)
                    .addChild(itemsForPurchaseText, itemLayout);
        }
    }

}
