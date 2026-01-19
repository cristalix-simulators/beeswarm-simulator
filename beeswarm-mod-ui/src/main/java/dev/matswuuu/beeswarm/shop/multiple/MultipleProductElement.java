package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.element.AmountInput;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.element.event.AmountInputUpdateEvent;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.shop.ProductElement;
import dev.matswuuu.beeswarm.shop.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import lombok.*;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import org.checkerframework.checker.units.qual.C;

import java.util.Set;
import java.util.stream.Collectors;

public class MultipleProductElement extends ProductElement {

    public MultipleProductElement(BuyProductModal modal, String shopName, ShopProduct product) {
        super(shopName, product);

        val nameText = new Text(product.getLocalizedName())
                .setAutoSkip(320)
                .setOriginAndAlign(Relative.CENTER);
        val closeText = new CloseText(modal)
                .setPos(new V3(-14, 0))
                .setOriginAndAlign(Relative.RIGHT);
        val header = new Mask()
                .setCarveOutlines(false, false, true, false)
                .setCarveSize(0)
                .setOutlineColor(Palette.getOutlineColor(Palette.GRAY_DARK_62))
                .setPos(new V3(0, -14))
                .setSize(new V3(380, nameText.getLines().length * 16 + (nameText.getLines().length - 1) * 8 + 14 + 8))
                .addChild(nameText, closeText);

        val itemImage = new Image()
                .setSize(new V3(114, 114))
                .setOriginAndAlign(Relative.TOP);
        ImageUtil.setTexture(itemImage, product.getTexture());

        val itemMask = new Mask()
                .setCarveSize(0)
                .setOutlineColor(Palette.getOutlineColor(Palette.GRAY_DARK_62))
                .setCarveOutlines(false, true, false, false)
                .setSize(new V3(380, 114 + 20))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(itemImage);

        val characteristics = getCharacteristicsElement(product);
        val statsScroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(380 - 14 - 28, Math.min(200, characteristics.size() * 24)))
                .addChild(characteristics);
        statsScroll.getLayout()
                .setSpacing(8);
        statsScroll.getHandle()
                .setColor(Palette.GREY_62);
        statsScroll.getBar()
                .setEnabled(statsScroll.getSizeY() >= 200)
                .setColor(Palette.GREY_DARK_62);
        val statsWrapper = new Container()
                .setSize(statsScroll.getSize().add(new V3(14, 0)))
                .addChild(statsScroll);
        val descriptionLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(statsWrapper, getItemElement(product));
        val descriptionWrapper = new Container()
                .setSize(new V3(380 - 28, descriptionLayout.getSizeY()))
                .addChild(descriptionLayout);

        val amountInput = new AmountInput()
                .setMin(product.getBasicAmount())
                .setStep(product.getBasicAmount())
                .setMaxLength(6)
                .setPlaceholder(I18N.BEESWARM_ELEMENT_SCREEN_SHOP_SINGLE_AMOUNT)
                .setSize(new V3(380 - 28 - 38 * 2, 38))
                .setEnabled(product.getLimit() == -1);
        amountInput.registerEvent(AmountInputUpdateEvent.class, event -> {
            amountSelected = event.getAmount();
            update();
        });

        buyButton.setOriginAndAlign(Relative.BOTTOM);
        buyButton.getTextElement().setAutoSkip(190);

        setInset(new V3(0, 14));
        setSpacing(14);
        setColor(Palette.GRAY_DARK_62);
        setOriginAndAlign(Relative.CENTER);
        addChild(header, itemMask, descriptionWrapper, amountInput, buyButton);
    }

    public static Set<AbstractElement<?>> getCharacteristicsElement(ShopProduct product) {
        val characteristics = product.getCharacteristics();
        if (characteristics.isEmpty()) {
            return CollectionUtils.setOf(
                    new Text(I18N.BEESWARM_SHOP_LARGE_NO_BUFFS)
                            .setAutoSkip(350)
            );
        } else {
            return characteristics.stream()
                    .map(characteristic -> NumberTextFormatter.newText(characteristic).setAutoSkip(380))
                    .collect(Collectors.toSet());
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
