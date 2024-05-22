package org.matswuuu.invoice.element;

import lombok.val;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

public class SmallInvoiceElement extends AbstractInvoiceElement {

    public SmallInvoiceElement(String name, String localizedName, int amount, int price) {
        super(name, localizedName);

        buyButton.setText(price + "\uE03B")
                .setSize(new V3(120, 40))
                .setPos(new V3(-20, -20))
                .setOriginAndAlign(Relative.BOTTOM);

        setSize(new V3(215, 200));
    }

}
