package org.matswuuu.invoice.category;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubscriptionInvoiceElement extends AbstractInvoiceElement {

    boolean state;

    public SubscriptionInvoiceElement(String name, String localizedName, Map<Integer, Integer> prices) {
        super(name, localizedName, prices);

        val price = prices.get(1);
        buyButton.setText(price + "\uE03B");

        setSize(new V3(400, 200));
    }

    public void setState(boolean state) {
        buyButton.setActive(!state);
        if (state) buyButton.setText("beeswarm.invoice.purchased");
    }

}
