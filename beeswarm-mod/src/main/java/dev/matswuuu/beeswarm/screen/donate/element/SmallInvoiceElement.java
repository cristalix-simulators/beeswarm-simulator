package dev.matswuuu.beeswarm.screen.donate.element;

import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class SmallInvoiceElement extends AbstractInvoiceElement {

    public SmallInvoiceElement(String name, String texture, String description, int amount, int price) {
        super(name, texture, description);

        buyButton.setText(price + "\uE03B")
                .setSize(new V3(120, 40))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
//        buyButton.onLeftClick(e ->
//                new AdvancedModTransfer()
//                        .writeString(name)
//                        .writeInt(1)
//                        .send("bss:donate"));

        image.setPos(new V3(0, -25))
                .setSize(new V3(85, 85))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip(description);

        setSize(new V3(215, 200));
        removeChild(descriptionText);
    }

}
