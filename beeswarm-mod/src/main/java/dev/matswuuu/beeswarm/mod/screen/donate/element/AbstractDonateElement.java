package dev.matswuuu.beeswarm.mod.screen.donate.element;

import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class AbstractDonateElement {

    CarvedRectangle backgroundElement = new CarvedRectangle();
    Image image;
    Text descriptionText;
    AbstractButton<?> buyButton;
    String name;
    String localizedName;
    String description;

    @NonFinal
    boolean bought;
    @NonFinal
    int amount = 1;
    @NonFinal
    int price;
    @NonFinal
    int discount;

    public AbstractDonateElement(String name,
                                 String texture,
                                 String localizedName,
                                 String description,
                                 String tooltip,
                                 int price) {
        this.name = name;
        this.localizedName = localizedName;
        this.description = description;
        this.price = price;
        this.image = new Image(texture);
        this.descriptionText = new Text(description);
        this.buyButton = new Button(price + " \uE03B");

        if (!tooltip.isEmpty()) {
            val tooltipData = TooltipData.builder()
                    .linesArray(tooltip)
                    .autoSkip(400)
                    .build();
            backgroundElement.setTooltip(tooltipData);
        }
        backgroundElement.addChild(image, descriptionText, buyButton);
    }

    public void setBought(boolean bought) {
        if (bought) buyButton.setText("beeswarm.invoice.purchased").setActive(false);
    }

    public void applyDiscount(int discount) {
        this.discount = discount;
        if (discount <= 0) {
            buyButton.setText(price + " \uE03B");
        } else {
            val text = String.format("§7§m%s§r %s\uE03B", price, price - price * discount / 100);
            buyButton.setText(text);
            ElementUtil.updateButtonSize(buyButton);
        }
    }

}
