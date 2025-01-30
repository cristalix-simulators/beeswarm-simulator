package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.element.SwitcherUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopItemElement extends AbstractItemElement {

    List<Long> amounts;

    @NonFinal
    long total;
    @NonFinal
    long selected;

//    public SmallShopItemElement() {
//        super(null);
//        this.amounts = new ArrayList<>();
//    }

    public SmallShopItemElement(SmallShopItemElementBuilder<?, ?> builder) {
        super(builder);
        this.amounts = builder.amounts;

        val nameText = new Text(localizedName)
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameMask = new Mask()
                .setSize(new V3(340, 42))
                .setPos(new V3(0, 10))
                .setOutlineColor(new Color("#FFA900"))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        val itemImagePosY = nameMask.getSize().getY() + 14;
        val itemImage = new Image(name)
                .setSize(new V3(160, 160))
                .setPosY(itemImagePosY)
                .setOriginAndAlign(Relative.TOP);

        val formattedAmounts = amounts.stream()
                .map(NumberFormatter::formatNumber)
                .collect(Collectors.toList());
        val amountContainerPosY = itemImagePosY + itemImage.getSize().getY();
        val amountSwitcher = new Switcher(formattedAmounts)
                .setId("amount-switcher")
                .setColor(new Color("#7E2D00"))
                .setSelectedColor(new Color("#D69100"))
                .setOutlineColor(new Color("#D29316"))
                .setPosY(amountContainerPosY + 14)
                .setOriginAndAlign(Relative.TOP)
                .setEnabled(amounts.size() > 1);
        amountSwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            selected = amounts.get(event.getIndex());
            updateButton();
        });

        val itemsForPurchaseText = new Text(I18N.BEESWARM_SHOP_SMALL_REQUIRED_ITEMS_FOR_PURCHASE)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val itemLayout = new HorizontalLayout(8)
                .setId("item-layout")
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        for (val e : itemPrice.entrySet())
            itemLayout.addChild(new ItemElement(e.getKey(), e.getValue()));
        val itemContainerPosY = amountContainerPosY + (amountSwitcher.isEnabled() ? amountSwitcher.getSize().getY() + 14 : 0);
        val itemContainer = new Container()
                .setSize(new V3(350, 64 + itemsForPurchaseText.getSize().getY() + 10))
                .setPos(new V3(24, itemContainerPosY + 14))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(itemLayout, itemsForPurchaseText)
                .setEnabled(!itemPrice.isEmpty());

        val button = new Button(ButtonColor.GREEN)
                .setId("equip-buy-button")
                .setPos(new V3(0, -24))
                .setOriginAndAlign(Relative.BOTTOM);
        button.registerEvent(ButtonActionEvent.class, event -> {
            new BuyItemEvent(name, selected).call();
            Enginex.getCurrentScreen().close();
        });

        setSizeX(340);
        setSizeY(itemContainerPosY + (itemContainer.isEnabled() ? itemContainer.getSize().getY() + 28 : 0) + 14 + button.getSize().getY() + 24);
        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameMask, itemImage, amountSwitcher, itemContainer, button);
    }

    @Override
    protected void updateButton() {
        super.updateButton();
        val button = getElementById("equip-buy-button", Button.class);

        if (honeyPrice > 0)
            button.setText(I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR, NumberFormatter.formatNumber(honeyPrice * selected)));

        ElementUtil.updateButtonSize(button);

        if (!itemPrice.isEmpty()) {
            val itemLayout = getElementById("item-layout", HorizontalLayout.class);
            for (val e : itemLayout.getChilds()) {
                val itemElement = ((ItemElement) e);
                val basicPrice = itemPrice.get(itemElement.getItemName());
                val price = basicPrice * selected / basicAmount;
                itemElement.updateAmount(price == 0 ? basicPrice : price);
            }
        }
    }

    public void setTotal(long total) {
        this.total = total;
        if (total > 0) selected = basicAmount;
        updateButton();
    }

}
