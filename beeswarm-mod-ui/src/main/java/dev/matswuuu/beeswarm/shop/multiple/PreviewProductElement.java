package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewProductElement extends CarvedRectangle {

    ShopProduct product;

    @NonFinal
    MultipleProductElement multipleProductElement;

    public PreviewProductElement(String shopName,
                                 ShopProduct product,
                                 BuyProductModal productModal) {
        this.product = product;

        val nameText = new Text(getLocalizedName())
                .setAutoSkip(190)
                .setOriginAndAlign(Relative.CENTER);
        val nameMask = new Mask()
                .setOutline(4)
                .setOutlineColor(new Color("#FFA900"))
                .setSize(new V3(222, 14 * 2 + 8 * 2 + 14))
                .setCarveCorners(true, true, false, false)
                .addChild(nameText)
                .setOriginAndAlign(Relative.TOP);

        val itemImage = new Image()
                .setSize(new V3(96, 96))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(itemImage, product.getTexture());

        val infoButton = new Button("Подробнее")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(222 - 16 * 2, 38))
                .setPos(new V3(0, -16))
                .setOriginAndAlign(Relative.BOTTOM);
        infoButton.registerEvent(ButtonLeftActionEvent.class, event -> productModal.open(shopName, product));

        setSize(new V3(222, 242));
        setOutline(4);
        setCarveSize(4);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameMask, itemImage, infoButton);
        setInteractive(true);

        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ProductTooltip.update(product);
            }
        });

    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, product.getItemName());
    }

}
