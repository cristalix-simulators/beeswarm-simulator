package org.matswuuu.invoice.category;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

public class CurrencyInvoiceElement extends AbstractInvoiceElement {

    public CurrencyInvoiceElement(String name, String localizedName, Map<Integer, Integer> prices) {
        super(name, localizedName, prices);

        val price = prices.get(1);
        buyButton.setText(price + "\uE03B");

        setSize(new V3(200, 200));
    }

}
