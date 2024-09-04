package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.element.shop.ItemElement;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.utils.Palette2;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SmallShopItemElement extends AbstractItemElement {

    final List<Long> amounts;

    @Setter
    boolean limitReached;
    boolean canPurchase;
    boolean canEquip;

    int index;

    public SmallShopItemElement(SmallShopItemElementBuilder<?, ?> builder) {
        super(builder);
        this.amounts = builder.amounts;

        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(350, 42))
                .setColor(Palette2.BROWN.alpha(0.62))
                .addChild(nameText);
        val nameCarvedY = nameCarved.getSize().getY();

        val itemImagePosY = nameCarvedY + 14;
        val itemImage = new Image(name)
                .setSize(new V3(100, 100))
                .setPos(new V3(14, itemImagePosY))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val amountScroll = new VerticalScalableScroll(amounts);
        amountScroll.setOriginAndAlign(Relative.TOP_RIGHT)
                .setPos(new V3(-14, itemImagePosY));

        val itemLayout = new HorizontalLayout(8)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        for (val e : itemPrice.entrySet())
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));

        val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_REQUIRED_ITEMS_FOR_PURCHASE)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val itemContainer = new Container()
                .setSize(new V3(372, 64 + itemsForPurchaseText.getSize().getY() + 10))
                .setPos(new V3(14, -24))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemLayout, itemsForPurchaseText);

        val button = new Button(ButtonColor.GREEN)
                .setId("equip-buy-button")
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .setActive(canEquip || canPurchase);
        button.registerEvent(MouseLeftReleaseEvent.class, event -> {
            new BuyItemEvent(name, amountScroll.getSelected()).call();
            Enginex.getCurrentScreen().close();
        });

        setSizeX(nameCarved.getSize().getX());
        setSizeY(itemImagePosY + itemImage.getSize().getY() + 14 + button.getSize().getY() + 14);
        setColor(new Color("#846F679E").alpha(0.62));
        setOutlineColor(Palette2.BROWN_DARK.alpha(0.62));
        setOriginAndAlign(new V3(0.24, 0.7));
        addChild(nameCarved, itemImage, amountScroll, itemContainer, button);

        this.index = 1;
        scrollAmount(-1);
    }

    private void scrollAmount(int side) {
        index = Math.min(Math.max(index + side, 0), amounts.size() - 1);
        getElementById("button-previous", Button.class)
                .setActive(index > 0);
        getElementById("button-next", Button.class)
                .setActive(index < amounts.size() - 1);

        val amount = amounts.get(index);
        getElementById("amount-text", Text.class)
                .setValue(Utils.formatNumber(amount));
        getElementById("price-text", Text.class)
                .setValue("§6" + Utils.formatNumber(honeyPrice * amount) + " §r\uE32C");
    }

    @Override
    protected void updateButton() {
        super.updateButton();
        val button = getElementById("equip-buy-button", Button.class);
        if (button.getText().getText().equals(I18N.BEESWARM_SHOP_BUTTON_BUY))
            button.setText(I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR, honeyPrice));
    }

}
