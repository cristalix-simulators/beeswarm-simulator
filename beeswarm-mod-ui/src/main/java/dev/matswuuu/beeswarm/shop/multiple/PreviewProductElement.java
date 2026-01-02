package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewProductElement extends Button {

    ShopProduct product;

    @NonFinal
    MultipleProductElement multipleProductElement;

    public PreviewProductElement(String shopName,
                                 ShopProduct product,
                                 BuyProductModal productModal) {
        this.product = product;
        val bought = productModal.getLimitMap().getOrDefault(product.getItemName(), false);

        val nameText = new Text(product.getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setAutoSkip(390)
                .setOriginAndAlign(Relative.CENTER);
        val nameMask = new Mask()
                .setOutline(2)
                .setOutlineColor(Palette.getOutlineColor(Palette.GRAY_DARK_62))
                .setSize(new V3(0, 46))
                .setCarveCorners(true, true, false, false)
                .addChild(nameText)
                .setOriginAndAlign(Relative.TOP);

        val itemImage = new Image()
                .setSize(new V3(128, 128))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(itemImage, product.getTexture());
        val itemImageLayout = new VerticalLayout()
                .setCarveCorners(true, false, false, true)
                .setInset(14)
                .setColor(bought ? Palette.GREEN_LIGHT_62 : Palette.GRAY_28)
                .addChild(itemImage);

        val price = product.getHoneyPrice();
        val priceText = new Text(
                product.getLocalizedName(),
                price > 0 ? String.format("\uE32C %s", NumberFormatter.formatNumber(price)) : ""
        );

        val itemPriceLayout = new HorizontalLayout()
                .setSpacing(10);
        for (val e : product.getItemPrice().entrySet()) {
            val itemName = e.getKey();
            val amount = e.getValue();
            val element = new ItemElement(itemName, amount);
            itemPriceLayout.addChild(element);
        }

        val infoLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(10)
                .addChild(priceText, itemPriceLayout);

        val infoContainer = new Container()
                .setSize(new V3(300, 96 + 28))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(infoLayout);

        val contentLayout = new HorizontalLayout()
                .addChild(itemImageLayout, infoContainer);
        val layout = new VerticalLayout()
                .addChild(contentLayout);
        nameMask.setSizeX(layout.getSizeX());

        setButtonColor(ButtonColor.GRAY_62);
        setSize(layout.getSize());
        addChild(layout);
        setActiveInstant(!bought);

        registerEvent(ButtonLeftActionEvent.class, event -> productModal.open(shopName, product));
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(product.getLocalizedName(), product.getCharacteristics(), "\uE3FE Купить");
            }
        });
    }

}
