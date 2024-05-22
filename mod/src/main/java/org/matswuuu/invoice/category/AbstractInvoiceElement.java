package org.matswuuu.invoice.category;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractInvoiceElement extends CarvedRectangle {

    Button buyButton = new Button();

    String name;
    String localizedName;
    Map<Integer, Integer> prices;

    protected AbstractInvoiceElement(String name, String localizedName, Map<Integer, Integer> prices) {
        this.name = name;
        this.localizedName = localizedName;
        this.prices = prices;

        buyButton.setSize(new V3(120, 40))
                .setPos(new V3(-20, -20))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val localizedNameText = new Text(localizedName)
                .setAutoSkip(200)
                .setSize(new V3(300, 100))
                .setPos(new V3(-10, 30))
                .setOriginAndAlign(Relative.TOP);

        setColor(Palette.GREY_DARK.alpha(0.62));
        addChild(buyButton, localizedNameText);
    }

}
