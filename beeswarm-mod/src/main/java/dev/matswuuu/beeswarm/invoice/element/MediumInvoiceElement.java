package dev.matswuuu.beeswarm.invoice.element;

import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class MediumInvoiceElement extends AbstractInvoiceElement {

    public MediumInvoiceElement(String name, String texture, String description, int price, boolean state) {
        super(name, texture, description);

        setState(state);

        buyButton.setText(price + "\uE03B");
        buyButton.onLeftClick(e ->
                new AdvancedModTransfer()
                        .writeString(name)
                        .writeInt(1)
                        .send("bss:donate"));

        image.setPos(new V3(-20, 20)).setOriginAndAlign(Relative.TOP_RIGHT);

        setSize(new V3(450, 200));
    }

    public void setState(boolean state) {
        buyButton.setActive(!state);
        if (state) buyButton.setText("beeswarm.invoice.purchased");
    }

}
