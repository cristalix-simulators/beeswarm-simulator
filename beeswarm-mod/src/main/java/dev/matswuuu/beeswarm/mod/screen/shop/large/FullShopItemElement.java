package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.layout.SizedHorizontalLayout;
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
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;

import java.util.*;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Container;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FullShopItemElement extends AbstractItemElement {

    List<Stat> stats = new ArrayList<>();

    public void init() {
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
                .setSpacing(14);

        if (stats.isEmpty()) {
            val noBuffsText = new Text(I18N.BEESWARM_SHOP_LARGE_NO_BUFFS)
                    .setAutoSkip(350);
            descriptionLayout.addChild(noBuffsText);
        } else {
            val statsLayout = new VerticalLayout()
                    .setSpacing(8);

            for (val stat : stats) {
                val textElement = new Text(stat.getI18n());
                textElement.setAutoSkip(330)
                        .addFormatter(NumberTextFormatter.numberFormatter(textElement));
                statsLayout.addChild(textElement);
            }

            descriptionLayout.addChild(statsLayout);
        }

        if (itemPrice.isEmpty()) {
            val noItemsText = new Text(I18N.BEESWARM_SHOP_LARGE_NO_ITEMS_REQUIRED)
                    .setAutoSkip(350);
            descriptionLayout.addChild(noItemsText);
        } else {
            val itemLayout = new HorizontalLayout(8)
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            for (val e : itemPrice.entrySet()) {
                itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
            }

            val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_LARGE_REQUIRED_ITEMS_FOR_PURCHASE)
                    .setOriginAndAlign(Relative.TOP_LEFT);
            val itemContainer = new VerticalLayout()
                    .setSpacing(8)
                    .setOriginAndAlign(Relative.BOTTOM_LEFT)
                    .addChild(itemsForPurchaseText, itemLayout);
            descriptionLayout.addChild(itemContainer);
        }

        val itemImage = new Image(name)
                .setSize(new V3(114, 114))
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);

        buyButton.setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .setActive(canEquip || canPurchase);
        buyButton.getTextElement().setAutoSkip(190);
        buyButton.registerEvent(ButtonActionEvent.class, event -> {
            new BuyItemEvent(name).call();
            Enginex.getCurrentScreen().close();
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

}
