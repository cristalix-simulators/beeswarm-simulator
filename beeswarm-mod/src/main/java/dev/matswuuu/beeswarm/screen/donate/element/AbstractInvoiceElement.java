package dev.matswuuu.beeswarm.screen.donate.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractInvoiceElement extends CarvedRectangle {

    Button buyButton = new Button();
    Image image = new Image();
    Text descriptionText = new Text();

    String name;
    String description;

    protected AbstractInvoiceElement(String name, String texture, String description) {
        this.name = name;
        this.description = description;

        buyButton.setSize(new V3(120, 40))
                .setPos(new V3(-20, -20))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        buyButton.onLeftClick(e -> Enginex.getCurrentScreen().close());

        image.setTexture(texture).setSize(new V3(70, 70));
        descriptionText.setValue(description)
                .setLineHeight(23)
                .setAutoSkip(300)
                .setSize(new V3(300, 70))
                .setPos(new V3(30, 25));

        setColor(Palette.GREY_DARK.alpha(0.62));
        addChild(buyButton, image, descriptionText);
    }

}
