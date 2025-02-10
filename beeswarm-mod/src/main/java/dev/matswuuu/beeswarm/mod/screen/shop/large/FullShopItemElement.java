package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FullShopItemElement extends AbstractItemElement {

    List<String> characteristics;

    public FullShopItemElement(FullShopItemElementBuilder<?, ?> builder) {
        super(builder);
        this.characteristics = builder.characteristics;

        // name (top side)
        val backText = new Text(I18N.BEESWARM_SHOP_BUTTON_BACK_TEXT)
                .setId("back-button")
                .setPos(new V3(24, 14));

        backText.registerEvent(HoverEvent.class, event ->
                Animation.play(backText, "scale", 0.07, (e, progress) -> {
                    val isHover = event.isHover();
                    val changeToColor = isHover ? Palette.ORANGE : Palette.WHITE;
                    e.setColor(e.getColor().progressTo(changeToColor, progress));
                })
        );

        val nameText = new Text(localizedName)
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setPosY(10)
                .setSize(new V3(614, 42))
                .setOutlineColor(new Color("#FFA900"))
                .setColor(Palette.WHITE.alpha(0))
                .setOriginAndAlign(Relative.TOP)
                .addChild(backText, nameText, signElement());
        val nameCarvedY = nameCarved.getSize().getY();

        // description (right side)
        val descriptionContainer = new Container()
                .setSize(new V3(400, 0))
                .setOriginAndAlign(Relative.RIGHT);

        var rightY = 0D; // characteristics y + item layout y
        if (characteristics.isEmpty()) {
            val noBuffsText = new Text(I18N.BEESWARM_SHOP_LARGE_NO_BUFFS)
                    .setAutoSkip(250)
                    .setScale(1.24)
                    .setPos(new V3(14, nameCarvedY + 14))
                    .setOriginAndAlign(Relative.TOP_LEFT);
            descriptionContainer.addChild(noBuffsText);
            rightY += noBuffsText.getSize().getY() + 14;
        } else {
            val characteristicsText = new Text(characteristics)
                    .setAutoSkip(372)
                    .setPos(new V3(14, nameCarvedY + 24))
                    .setOriginAndAlign(Relative.TOP_LEFT);
            descriptionContainer.addChild(characteristicsText);
            rightY += characteristicsText.getSize().getY() + 14;
        }

        if (itemPrice.isEmpty()) {
            val noItemsText = new Text(I18N.BEESWARM_SHOP_LARGE_NO_ITEMS_REQUIRED)
                    .setAutoSkip(250)
                    .setScale(1.24)
                    .setPos(new V3(14, -24))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            descriptionContainer.addChild(noItemsText);
            rightY += noItemsText.getSize().getY() + 14;
        } else {
            val itemLayout = new HorizontalLayout(8)
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            for (val e : itemPrice.entrySet())
                itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));

            val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_LARGE_REQUIRED_ITEMS_FOR_PURCHASE)
                    .setScale(1.16)
                    .setOriginAndAlign(Relative.TOP_LEFT);
            val itemContainer = new Container()
                    .setSize(new V3(372, 64 + itemsForPurchaseText.getSize().getY() + 10))
                    .setPos(new V3(14, -34))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT)
                    .addChild(itemLayout, itemsForPurchaseText);
            descriptionContainer.addChild(itemContainer);

            rightY += itemContainer.getSize().getY() + 14 + 18;
        }

        // item (left side)
        val itemImage = new Image(name)
                .setSize(new V3(114, 114))
                .setPos(new V3(0, -10))
                .setOriginAndAlign(Relative.CENTER);

        val button = new Button(ButtonColor.GREEN)
                .setId("equip-buy-button")
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .setActive(canEquip || canPurchase);
        button.getTextElement().setAutoSkip(138);
        button.registerEvent(ButtonActionEvent.class, event -> {
            new BuyItemEvent(name).call();
            Enginex.getCurrentScreen().close();
        });

        val outlinedMask = new Mask()
                .setCarveCorners(true, true, false, true)
                .setSizeX(202)
                .setOutlineColor(new Color("#FFA900"))
                .addChild(button, itemImage);
        val mask = new Mask(true)
                .setPos(new V3(8, -8))
                .setSize(new V3(212, 58))
                .addChild(outlinedMask);
        val leftY = itemImage.getSize().getY() + 22 +
                button.getSize().getY() + 14;

        val y = nameCarvedY + 22 + Math.max(leftY, rightY) + 20;
        outlinedMask.setSizeY(y);
        descriptionContainer.setSizeY(y);

        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setSize(new V3(614, y));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameCarved, mask, descriptionContainer);
    }

    private Container signElement() {
        val priceText = new Text(NumberFormatter.formatNumber(honeyPrice) + " \uE32C")
                .setId("price-text")
                .setScale(1.64)
                .setOriginAndAlign(new V3(0.5, 0.74));

        val sign = new Image("shop_sign")
                .setSize(new V3(152, 176))
                .setOriginAndAlign(Relative.TOP)
                .addChild(priceText);
        val signContainer = new Container()
                .setPos(new V3(-24, 10))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setRenderLayer(1)
                .addChild(sign)
                .setEnabled((honeyPrice > 0) || (honeyPrice == 0 && itemPrice.isEmpty()));

        signContainer.registerEvent(PostTickEvent.class, event -> {
            if (!Animation.hasAnimation(signContainer, "move")) {
                val settingsService = BeanInjector.getInstance().get(SettingsService.class);
                if (!settingsService.getBoolean("enable-shop-sign-movement")) return;

                Animation.play(signContainer, "move", RandomUtils.nextDouble(3, 4.4), EasingFunc.EASE_IN_OUT_CUBIC, (e, progress) ->
                        signContainer.setRotationZ(-progress * 44 + 14)
                ).playAfter(signContainer, "move", RandomUtils.nextDouble(3, 4.4), EasingFunc.EASE_IN_OUT_CUBIC, (e, progress) ->
                        signContainer.setRotationZ((1 - progress) * -44 + 14)
                );
            }
        });

        return signContainer;
    }

    @Override
    public void setCanPurchase(Set<String> missingItems,
                               boolean isEnoughHoney) {
        super.setCanPurchase(missingItems, isEnoughHoney);

        val text = isEnoughHoney ?
                NumberFormatter.formatNumber(honeyPrice) + " \uE32C" :
                "§c" + NumberFormatter.formatNumber(honeyPrice) + " §r\uE32C";
        getElementById("price-text", Text.class).setValue(text);
    }

}
