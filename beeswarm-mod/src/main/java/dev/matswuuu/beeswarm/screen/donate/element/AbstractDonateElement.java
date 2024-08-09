package dev.matswuuu.beeswarm.screen.donate.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class AbstractDonateElement {

    CarvedRectangle backgroundElement = new CarvedRectangle();
    Image image;
    Text descriptionText;
    Button buyButton;
    String name;
    String description;

    @NonFinal
    boolean bought;
    @NonFinal
    int amount = 1;
    @NonFinal
    int price;

    public AbstractDonateElement(String name, String texture, String description,
                                 String tooltip, int price) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = new Image(texture);
        this.descriptionText = new Text(description);
        this.buyButton = new Button(price + " \uE03B");

        if (!tooltip.isEmpty()) backgroundElement.setTooltip(tooltip);
        backgroundElement.addChild(image, descriptionText, buyButton);
    }

    public void setBought(boolean bought) {
        if (bought) buyButton.setText("beeswarm.invoice.purchased").setActive(false);
    }

}
