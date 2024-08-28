package dev.matswuuu.beeswarm;

import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.Map;

public class Element extends CarvedRectangle {

    public Element(
            String name,
            String localizedName,
            long honeyPrice,
            List<String> characteristics,
            Map<String, Long> itemPrice,
            boolean limitReached,
            boolean canPurchase,
            boolean canEquip
    ) {
        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(594, 42))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .addChild(nameText);

        val nameCarvedY = nameCarved.getSize().getY();
        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(300, 800));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameCarved);
    }

}
