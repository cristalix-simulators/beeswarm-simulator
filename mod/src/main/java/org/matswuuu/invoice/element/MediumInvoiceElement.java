package org.matswuuu.invoice.element;

import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

public class MediumInvoiceElement extends AbstractInvoiceElement {

    public MediumInvoiceElement(String name, String localizedName, int price, boolean state) {
        super(name, localizedName);

        setState(state);

        buyButton.setText(price + "\uE03B");
        buyButton.onLeftClick(e -> {
            Enginex.getCurrentScreen().close();

            new AdvancedModTransfer()
                    .writeString(name)
                    .writeInt(1)
                    .send("bss:donate");
        });

        setSize(new V3(400, 200));
    }

    public void setState(boolean state) {
        buyButton.setActive(!state);
        if (state) buyButton.setText("beeswarm.invoice.purchased");
    }

}
