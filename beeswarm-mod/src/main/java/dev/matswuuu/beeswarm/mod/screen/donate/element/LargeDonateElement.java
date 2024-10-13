package dev.matswuuu.beeswarm.mod.screen.donate.element;

import dev.matswuuu.beeswarm.mod.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class LargeDonateElement extends AbstractDonateElement {

    AbstractButton<?> selected;

    public LargeDonateElement(String name,
                              String texture,
                              String localizedName,
                              String description,
                              String tooltip,
                              List<Integer> prices,
                              List<Integer> amounts) {
        super(name, texture, localizedName, description, tooltip, prices.get(0));

        descriptionText.setAutoSkip(275)
                .setPos(new V3(68, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        image.setSize(new V3(42, 42))
                .setPos(new V3(12, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        buyButton.setSize(new V3(104, 34))
                .setPos(new V3(-12, -12))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val amountsVertical = new HorizontalLayout(8)
                .setPos(new V3(12, -12))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        for (int i = 0; i < amounts.size(); i++) {
            val amount = amounts.get(i);
            val price = prices.get(i);

            val button = new Button("x" + Utils.formatNumber(amount))
                    .setPlaySound(i != 0) // чтобы при первом открытии не было звука
                    .setSize(new V3(62, 34));
            button.registerEvent(ButtonActionEvent.class, event -> {
                this.amount = amount;
                this.price = price;
                buyButton.setText(price + " \uE03B");

                if (selected != null) selected.setActive(true);
                selected = button;
                button.setActive(false).setPlaySound(true);
            });

            amountsVertical.addChild(button);
        }

        val firstButton = amountsVertical.getChilds().get(0);
        firstButton.fireEvent(new MouseLeftClickEvent(firstButton));

        backgroundElement.setSize(new V3(364, 120))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .addChild(amountsVertical);
    }

}
