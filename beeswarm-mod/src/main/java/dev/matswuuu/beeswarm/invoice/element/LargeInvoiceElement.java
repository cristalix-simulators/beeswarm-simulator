package dev.matswuuu.beeswarm.invoice.element;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LargeInvoiceElement extends AbstractInvoiceElement {

    @NonFinal
    Button last;
    @NonFinal
    Map.Entry<Integer, Integer> selected;

    public LargeInvoiceElement(String name, String texture, String description, Map<Integer, Integer> prices) {
        super(name, texture, description);

        createAmountRectangles(prices);

        buyButton.onLeftClick(e ->
                new AdvancedModTransfer()
                        .writeString(name)
                        .writeInt(selected == null ? 1 : selected.getKey())
                        .send("bss:donate"));

        image.setPos(new V3(-20, 20)).setOriginAndAlign(Relative.TOP_RIGHT);

        setSize(new V3(450, 170));
    }

    private void createAmountRectangles(Map<Integer, Integer> prices) {
        val layout = new HorizontalLayout(10)
                .setPos(new V3(20, -20))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        addChild(layout);

        val color = ButtonColor.BLUE;
        for (val e : prices.entrySet()) {
            val button = new Button("x" + Utils.formatNumber(e.getKey()))
                    .setHoverColor(color.getActiveColor())
                    .setSize(new V3(60, 45));
            button.onHover((element, state) -> {
                if ((last != null) && !last.equals(element))
                    last.setColor(state ? color.getDefaultColor() : color.getActiveColor());
            });
            button.onLeftClick(element -> {
                if (last != null) last.setColor(color.getDefaultColor());
                element.setColor(color.getActiveColor());
                last = (Button) element;
                selected = e;

                buyButton.setText(e.getValue() + "\uE03B");
            });

            layout.addChild(button);
        }

        val first = layout.getChilds().get(0);
        first.setHoverState(true);
        first.mouseClick(0);
    }

}
