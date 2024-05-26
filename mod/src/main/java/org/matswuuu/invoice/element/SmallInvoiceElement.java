package org.matswuuu.invoice.element;

import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class SmallInvoiceElement extends AbstractInvoiceElement {

    public SmallInvoiceElement(String name, String localizedName, int amount, int price) {
        super(name, localizedName);

        buyButton.setText(price + "\uE03B")
                .setSize(new V3(120, 40))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
        buyButton.onLeftClick(e -> {
            Enginex.getCurrentScreen().close();

            new AdvancedModTransfer()
                    .writeString(name)
                    .writeInt(1)
                    .send("bss:donate");
        });

        setSize(new V3(215, 200));
    }

}
