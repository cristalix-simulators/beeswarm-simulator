package dev.matswuuu.beeswarm.element;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

public class InputConfirmRectangle extends AbstractCarvedRectangle<InputConfirmRectangle> {

    public InputConfirmRectangle(int total) {
        super(0, 0);

        val input = new Input()
                .setFilter(Input.NUMBERS_FILTER)
                .setScale(new V3(1.05, 1.05))
                .setSize(new V3(250, 35))
                .setOriginAndAlign(Relative.LEFT)
                .setPlaceHolder(I18n.of("beeswarm.util.amountscreen", Utils.formatNumber(total)))
                .setEnabled(true);

        val confirmButton = new Button("\uE0EB", ButtonColor.GREEN)
                .setActive(false)
                .setPlaySound(true)
                .setScale(new V3(1.1, 1.1))
                .setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.RIGHT);

        input.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            val empty = text.isEmpty();
            if (text.startsWith("0")) event.setText("1");
            if (!empty && Integer.parseInt(text) > total)
                event.setText(String.valueOf(total));

            confirmButton.setActive(!empty);
        });

        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            val amount = Integer.parseInt(input.getText());
//            fireEvent(new InputConfirmEvent(this, amount));
        });

        setSize(new V3(320, 35));
        setColor(Palette.WHITE.alpha(0));
        addChild(input, confirmButton);
    }

}
