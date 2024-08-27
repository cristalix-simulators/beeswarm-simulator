package dev.matswuuu.beeswarm.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FullShopItemElement extends CarvedRectangle {

    String name;
    String localizedName;
    List<String> characteristics;
    long honeyPrice;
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
            List<String> characteristics,
            long honeyPrice,
            Map<String, Long> itemPrice,
            boolean limitReached,
            boolean canPurchase,
            boolean canEquip
    ) {
        this.name = name;
        this.localizedName = localizedName;
        this.characteristics = characteristics;
        this.honeyPrice = honeyPrice;
        this.itemPrice = itemPrice;
        this.limitReached = limitReached;
        this.canPurchase = canPurchase;
        this.canEquip = canEquip;

        // name (top side)
        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(594, 42))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .addChild(nameText, signElement());
        val nameCarvedY = nameCarved.getSize().getY();

        // description (right side)
        val descriptionContainer = new Container()
                .setSize(new V3(400, 0))
                .setOriginAndAlign(Relative.RIGHT);

        var rightY = 0D; // characteristics y + item layout y
        if (characteristics.isEmpty()) {
            val noBuffsText = new Text("§7Предмет не имеет усиливающих эффектов")
                    .setAutoSkip(250)
                    .setScale(1.24)
                    .setPos(new V3(24, nameCarvedY + 24))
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

                val itemsForPurchaseText = new Text("beeswarm.shop.required-items-for-purchase")
                        .setScale(1.16)
                        .setOriginAndAlign(Relative.TOP_LEFT);
                val itemContainer = new Container()
                        .setSize(new V3(372, 64 + itemsForPurchaseText.getSize().getY() + 14))
                        .setPos(new V3(14, -14))
                        .setOriginAndAlign(Relative.BOTTOM_LEFT)
                        .addChild(itemLayout, itemsForPurchaseText);
                descriptionContainer.addChild(itemContainer);

                rightY += itemContainer.getSize().getY() + 14;
            }
        }

        if (itemPrice.isEmpty()) {
            val noItemsText = new Text("§7Предмет не требует ингредиентов для покупки")
                    .setAutoSkip(250)
                    .setScale(1.24)
                    .setPos(new V3(24, -24))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            descriptionContainer.addChild(noItemsText);
        }

        // item (left side)
        val itemImage = new Image(name)
                .setSize(new V3(114, 114))
                .setPos(new V3(0, -14))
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
                .setPos(new V3(-4, -4))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val image = new Image(itemName)
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);

        return new CarvedRectangle()
                .setId(itemName + "-carved")
                .setOutlineColor(Palette.GREY.alpha(0.62))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(64, 64))
                .addChild(image, amountText);
    }

    private void updateButton() {
        String text;
        if (canEquip) text = "beeswarm.shop.equip";
        else if (limitReached) text = "Максмиум куплено";
        else text = "beeswarm.shop.buy";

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
            val outlineColor = missingItems.contains(itemName) ? Palette.RED_LIGHT : Palette.GREY;
            getElementById(itemName + "-carved", CarvedRectangle.class)
                    .setOutlineColor(outlineColor.alpha(0.62));
        }

        val text = isEnoughHoney ?
                Utils.formatNumber(honeyPrice) + " \uE32C" :
                "§c" + Utils.formatNumber(honeyPrice) + " §r\uE32C";
        getElementById("price-text", Text.class).setValue(text);
        updateButton();
    }

    public void setCanEquip(boolean state) {
        System.out.println(state);;
        this.canEquip = state;
        updateButton();
    }

}
