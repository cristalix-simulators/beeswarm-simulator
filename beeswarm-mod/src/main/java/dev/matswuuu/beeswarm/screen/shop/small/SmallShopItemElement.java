package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.element.CarvedRectangleBuilder;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.utils.Palette2;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.Map;
import java.util.Set;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopItemElement extends AbstractItemElement {

    List<Long> amounts;

    @Setter
    @NonFinal
    boolean limitReached;
    @NonFinal
    boolean canPurchase;
    @NonFinal
    boolean canEquip;

    @NonFinal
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
                .setSize(new V3(200, 200))
                .setPos(new V3(0, itemImagePosY))
                .setOriginAndAlign(Relative.TOP);

        val button = new Button(ButtonColor.GREEN)
                .setId("equip-buy-button")
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM)
                .setActive(canEquip || canPurchase);
        button.registerEvent(MouseLeftReleaseEvent.class, event -> {
            new BuyItemEvent(name).call();
            Enginex.getCurrentScreen().close();
        });

        setSizeX(nameCarved.getSize().getX());
        setSizeY(itemImagePosY + itemImage.getSize().getY() + 14 + button.getSize().getY() + 14);
        setColor(new Color("#846F679E").alpha(0.62));
        setOutlineColor(Palette2.BROWN_DARK.alpha(0.62));
        setOriginAndAlign(new V3(0.24, 0.7));
        addChild(nameCarved, itemImage, button);

        val priceText = new Text()
                .setId("price-text")
                .setScale(1.64)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);

        val buttonPrevious = new Button("\uE40C")
                .setId("button-previous")
                .setHoverColor(Palette2.BROWN_LIGHT)
                .setColor(Palette2.BROWN)
                .setActiveColor(Palette2.BROWN_DARK)
                .setDisableColor(Palette2.BROWN_DARK.alpha(0.62))
                .setSize(new V3(38, 38))
                .setOriginAndAlign(Relative.LEFT);
        buttonPrevious.registerEvent(MouseLeftReleaseEvent.class, event -> scrollAmount(-1));
        val buttonNext = new Button("\uE40D")
                .setId("button-next")
                .setHoverColor(Palette2.BROWN_LIGHT)
                .setColor(Palette2.BROWN)
                .setActiveColor(Palette2.BROWN_DARK)
                .setDisableColor(Palette2.BROWN_DARK.alpha(0.62))
                .setSize(new V3(38, 38))
                .setOriginAndAlign(Relative.RIGHT);
        buttonNext.registerEvent(MouseLeftReleaseEvent.class, event -> scrollAmount(1));
        val amountText = new Text()
                .setId("amount-text")
                .setAutoSkip(256)
                .setOriginAndAlign(Relative.CENTER);
        val amountSelectionPosY = 14 + priceText.getSize().getY() * 1.64 + 14;
        val amountSelection = new CarvedRectangle()
                .setSize(new V3(206, 38))
                .setColor(Palette2.BROWN.alpha(0.62))
                .setPos(new V3(0, amountSelectionPosY))
                .setOriginAndAlign(Relative.TOP)
                .addChild(buttonPrevious, buttonNext, amountText);

        val rightCarved = new CarvedRectangle()
                .setSizeX(206 + 28)
                .setSizeY(amountSelectionPosY + amountSelection.getSize().getY() + 14)
                .setColor(new Color("#846F679E").alpha(0.62))
                .setOutlineColor(Palette2.BROWN_DARK.alpha(0.62))
                .setAlign(new V3(1.2, 0))
                .addChild(priceText, amountSelection);
        addChild(rightCarved);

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

}
