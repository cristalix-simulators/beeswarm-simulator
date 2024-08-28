package dev.matswuuu.beeswarm.screen.shop.large;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.TriConsumer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.function.BiConsumer;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FullShopItemElement extends CarvedRectangle {

    String name;
    String localizedName;
    long honeyPrice;
    List<String> characteristics;
    Map<String, Long> itemPrice;

    @Setter
    @NonFinal
    boolean limitReached;
    @NonFinal
    boolean canPurchase;
    @NonFinal
    boolean canEquip;

    public FullShopItemElement(
            String name,
            String localizedName,
            long honeyPrice,
            List<String> characteristics,
            Map<String, Long> itemPrice,
            boolean limitReached,
            boolean canPurchase,
            boolean canEquip
    ) {
        this.name = name;
        this.localizedName = localizedName;
        this.honeyPrice = honeyPrice;
        this.characteristics = characteristics;
        this.itemPrice = itemPrice;
        this.limitReached = limitReached;
        this.canPurchase = canPurchase;
        this.canEquip = canEquip;

        // name (top side)
        val backText = new Text("\uE3E3 Назад")
                .setId("back-button")
                .setPos(new V3(14, 14));
        backText.registerEvent(HoverEvent.class, event -> {
            Animation.stop(backText, "scale");
            Animation.play(backText, "scale", 0.15, (e, progress) ->
                    e.setScale(1 + 0.02 * (event.isHover() ? progress : 1 - progress))
            );
        });

        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(594, 42))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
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
        } else {
            val characteristicsText = new Text(characteristics.toArray(new String[0]))
                    .setAutoSkip(372)
                    .setPos(new V3(14, nameCarvedY + 14))
                    .setOriginAndAlign(Relative.TOP_LEFT);
            descriptionContainer.addChild(characteristicsText);
            rightY += characteristicsText.getSize().getY() + 14;

            if (!itemPrice.isEmpty()) {
                val itemLayout = new HorizontalLayout(8)
                        .setOriginAndAlign(Relative.BOTTOM_LEFT);
                for (val e : itemPrice.entrySet())
                    itemLayout.addChild(createItemElement(e.getKey(), e.getValue()));

                val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_REQUIRED_ITEMS_FOR_PURCHASE)
                        .setScale(1.16)
                        .setOriginAndAlign(Relative.TOP_LEFT);
                val itemContainer = new Container()
                        .setSize(new V3(372, 64 + itemsForPurchaseText.getSize().getY() + 10))
                        .setPos(new V3(14, -24))
                        .setOriginAndAlign(Relative.BOTTOM_LEFT)
                        .addChild(itemLayout, itemsForPurchaseText);
                descriptionContainer.addChild(itemContainer);

                rightY += itemContainer.getSize().getY() + 14;
            }
        }

        if (itemPrice.isEmpty()) {
            val noItemsText = new Text(I18N.BEESWARM_SHOP_LARGE_NO_ITEMS_REQUIRED)
                    .setAutoSkip(250)
                    .setScale(1.24)
                    .setPos(new V3(14, -14))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            descriptionContainer.addChild(noItemsText);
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
        button.getText().setAutoSkip(138);
        button.registerEvent(MouseLeftReleaseEvent.class, event -> {
            new BuyItemEvent(name).call();
            Enginex.getCurrentScreen().close();
        });

        val outlinedMask = new Mask()
                .setCarveCorners(true, true, false, true)
                .setSize(new V3(194, 0))
                .setPos(new V3(-2, 0))
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .addChild(button, itemImage);
        val mask = new Mask(true)
                .setPos(new V3(2, 0))
                .setSize(new V3(192, 46))
                .addChild(outlinedMask);
        val leftY = itemImage.getSize().getY() + 22 +
                button.getSize().getY() + 14;

        val y = nameCarvedY + 22 + Math.max(leftY, rightY);
        outlinedMask.setSizeY(y);
        descriptionContainer.setSizeY(y);

        setSize(new V3(594, y));
        setColor(Palette.GREY_DARK.alpha(0.62));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameCarved, mask, descriptionContainer);
    }

    private Container signElement() {
        val priceText = new Text(Utils.formatNumber(honeyPrice) + " \uE32C")
                .setId("price-text")
                .setScale(1.64)
                .setOriginAndAlign(new V3(0.5, 0.74));

        val sign = new Image("shop_sign")
                .setSize(new V3(152, 176))
                .setOriginAndAlign(Relative.TOP)
                .addChild(priceText);
        val signContainer = new Container()
                .setPos(new V3(-14, 10))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setRenderLayer(1)
                .addChild(sign);

        val random = new Random();
        signContainer.registerEvent(PostTickEvent.class, event -> {
            if (!Animation.hasAnimation(signContainer, "move")) {
                Animation.play(signContainer, "move", random.nextDouble(3, 4.4), EasingFunc.EASE_IN_OUT_CUBIC, (e, progress) ->
                        signContainer.setRotationZ(-progress * 44 + 14)
                ).playAfter(signContainer, "move", random.nextDouble(3, 4.4), EasingFunc.EASE_IN_OUT_CUBIC, (e, progress) ->
                        signContainer.setRotationZ((1 - progress) * -44 + 14)
                );
            }
        });

        return signContainer;
    }

    private CarvedRectangle createItemElement(String itemName, long amount) {
        val amountText = new Text(String.valueOf(amount))
                .setPos(new V3(0, 18))
                .setOriginAndAlign(Relative.BOTTOM);
        val image = new Image(itemName)
                .setSize(new V3(42, 42))
                .setOriginAndAlign(Relative.CENTER);



        val carved = new CarvedRectangle()
                .setId(itemName + "-carved")
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(58, 58))
                .addChild(image, amountText);
        playItemAnimation(carved);
        return carved;
    }

    private void playItemAnimation(CarvedRectangle element) {
        TriConsumer<Color, Color, Double> consumer = (color1, color2, progress) -> {
            val outlineColor = element.getOutlineColor();

            if (outlineColor != null && !outlineColor.equals(Palette.GREEN_LIGHT.alpha(0.62)))
                element.setOutlineColor(color1.progressTo(color2, progress).setAlpha(0.62));
        };

        Animation.play(element, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED_LIGHT, Palette.RED, progress)
        ).playAfter(element, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED, Palette.RED_LIGHT, progress)
        ).onComplete(this::playItemAnimation);
    }

    private void updateButton() {
        String text;
        if (canEquip) text = I18N.BEESWARM_SHOP_BUTTON_EQUIP;
        else if (limitReached) text = I18N.BEESWARM_SHOP_BUTTON_LIMIT_REACHED;
        else text = I18N.BEESWARM_SHOP_BUTTON_BUY;

        boolean active;
        if (limitReached && canEquip) active = true;
        else if (limitReached) active = false;
        else active = canPurchase;

        val button = getElementById("equip-buy-button", Button.class);
        button.setText(text)
                .setSize(new V3(166, 38 + button.getText().getLines().length * 12 - 12))
                .setActive(active);
    }

    public void setCanPurchase(boolean state, Set<String> missingItems,
                               boolean isEnoughHoney) {
        this.canPurchase = state;

        for (var itemName : itemPrice.keySet()) {
            val outlineColor = missingItems.contains(itemName) ? Palette.RED_LIGHT : Palette.GREEN_LIGHT;
            getElementById(itemName + "-carved", AbstractCarvedRectangle.class)
                    .setOutlineColor(outlineColor.alpha(0.62));
        }

        val text = isEnoughHoney ?
                Utils.formatNumber(honeyPrice) + " \uE32C" :
                "§c" + Utils.formatNumber(honeyPrice) + " §r\uE32C";
        getElementById("price-text", Text.class).setValue(text);
        updateButton();

        String tooltipText = null;
        if (!missingItems.isEmpty() && !isEnoughHoney)
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY_AND_ITEMS;
        else if (!missingItems.isEmpty())
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_ITEMS;
        else if (!isEnoughHoney)
            tooltipText = I18N.BEESWARM_SHOP_BUTTON_CAN_NOT_BUY_NOT_ENOUGH_HONEY;

        TooltipData tooltip = tooltipText == null ? null :
                TooltipData.builder().linesArray(tooltipText).build();
        getElementById("equip-buy-button").setTooltip(tooltip);
    }

    public void setCanEquip(boolean state) {
        this.canEquip = state;
        updateButton();
    }

}
