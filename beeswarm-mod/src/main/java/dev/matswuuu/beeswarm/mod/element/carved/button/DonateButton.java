package dev.matswuuu.beeswarm.mod.element.carved.button;

import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.val;
import ru.cristalix.enginex.element.MaterialButton;
import ru.cristalix.enginex.json.annotation.EnginexJsonVar;
import ru.cristalix.enginex.util.math.V3;

public class DonateButton extends MaterialButton {

    public static double discount;

    @Override
    public DonateButton setText(String text) {
        textElement.setValue(text);
        setSize(new V3(32 + textElement.getSize().getX(), 38));
        return this;
    }

    public DonateButton setPrice(int price) {
        if (discount <= 0) {
            setText(price + " \uE03B");
        } else {
            val finalPrice = price - price * discount / 100;
            val text = String.format("§7§m%s§r %s\uE03B", price, finalPrice);
            setText(text);
        }

        return this;
    }

}
