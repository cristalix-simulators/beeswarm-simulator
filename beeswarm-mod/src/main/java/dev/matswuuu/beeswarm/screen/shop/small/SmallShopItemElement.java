package dev.matswuuu.beeswarm.screen.shop.small;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.Map;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopItemElement extends CarvedRectangle {

    String name;
    String localizedName;
    long honeyPrice;
    Map<String, Long> itemPrice;
    List<Integer> amounts;

    public SmallShopItemElement(
            String name,
            String localizedName,
            long honeyPrice,
            Map<String, Long> itemPrice,
            List<Integer> amounts
    ) {
        this.name = name;
        this.localizedName = localizedName;
        this.honeyPrice = honeyPrice;
        this.itemPrice = itemPrice;
        this.amounts = amounts;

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
