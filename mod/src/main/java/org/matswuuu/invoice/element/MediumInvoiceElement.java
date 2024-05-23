package org.matswuuu.invoice.element;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

public class MediumInvoiceElement extends AbstractInvoiceElement {

    public MediumInvoiceElement(String name, String localizedName, int price, boolean state) {
        super(name, localizedName);

        setState(state);

        buyButton.setText(price + "\uE03B");

        setSize(new V3(400, 200));
    }

    public void setState(boolean state) {
        buyButton.setActive(!state);
        if (state) buyButton.setText("beeswarm.invoice.purchased");
    }

}
