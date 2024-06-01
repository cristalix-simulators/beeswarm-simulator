package org.matswuuu.invoice.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractInvoiceElement extends CarvedRectangle {

    Button buyButton = new Button();
    Image image = new Image();
    Text localizedNameText = new Text();

    String name;
    String localizedName;

    protected AbstractInvoiceElement(String name, String texture, String localizedName) {
        this.name = name;
        this.localizedName = localizedName;

        buyButton.setSize(new V3(120, 40))
                .setPos(new V3(-20, -20))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        buyButton.onLeftClick(e -> Enginex.getCurrentScreen().close());

        image.setTexture(texture).setSize(new V3(70, 70));
        localizedNameText.setValue(localizedName)
                .setLineHeight(23)
                .setAutoSkip(300)
                .setSize(new V3(300, 70))
                .setPos(new V3(30, 25));

        setColor(Palette.GREY_DARK.alpha(0.62));
        addChild(buyButton, image, localizedNameText);
    }

}
