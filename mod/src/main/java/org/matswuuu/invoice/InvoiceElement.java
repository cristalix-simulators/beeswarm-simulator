package org.matswuuu.invoice;

import dev.xdark.clientapi.event.input.MousePress;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.java.games.input.Mouse;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.HoverController;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceElement extends CarvedRectangle {

    Button buyButton = new Button();

    @NonFinal
    Button last;

    public InvoiceElement(String name, String localizedName, Map<Integer, Integer> prices, boolean state) {
        setState(state);

        buyButton.setSize(new V3(100, 40))
                .setPos(new V3(-20, -20))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val localizedNameText = new Text(localizedName)
                .setAutoSkip(200)
                .setSize(new V3(300, 100))
                .setPos(new V3(-10, 30))
                .setOriginAndAlign(Relative.TOP);

        createAmountRectangles(prices);

        buyButton.onLeftClick(e -> {
            Enginex.getCurrentScreen().close();

            new AdvancedModTransfer()
                    .writeString(name)
                    .send("bss:donate");
        });

        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(400, 200));
        addChild(buyButton, localizedNameText);
    }

    private void createAmountRectangles(Map<Integer, Integer> prices) {
        if (prices.size() > 1) {
            val layout = new HorizontalLayout(10)
                    .setPos(new V3(20, -20))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT);
            addChild(layout);

            val color = ButtonColor.BLUE;
            for (val e : prices.entrySet()) {
                val button = new Button("x" + e.getKey())
                        .setHoverColor(color.getActiveColor())
                        .setSize(new V3(45, 45));
                button.onHover((element, state) -> {
                    if ((last != null) && !last.equals(element))
                        last.setColor(state ? color.getDefaultColor() : color.getActiveColor());
                });
                button.onLeftClick(element -> {
                    if (last != null) last.setColor(color.getDefaultColor());
                    element.setColor(color.getActiveColor());
                    last = (Button) element;

                    buyButton.setText(e.getValue() + "\uE03B");
                });

                layout.addChild(button);
            }

            val first = layout.getChilds().get(0);
            first.setHoverState(true);
            first.mouseClick(0);
        } else {
            buyButton.setText(prices.get(1) + "\uE03B");
        }
    }

    public void setState(boolean state) {
        buyButton.setActive(!state);

        if (state) buyButton.setText("beeswarm.invoice.purchased");
    }

}
