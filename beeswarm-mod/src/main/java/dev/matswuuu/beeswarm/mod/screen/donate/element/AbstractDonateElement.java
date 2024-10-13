package dev.matswuuu.beeswarm.mod.screen.donate.element;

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
        this.buyButton = new MaterialButton(price + " \uE03B");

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

}
