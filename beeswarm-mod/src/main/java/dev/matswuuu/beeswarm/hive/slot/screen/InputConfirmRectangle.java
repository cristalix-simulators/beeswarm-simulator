package dev.matswuuu.beeswarm.hive.slot.screen;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InputConfirmRectangle extends Rectangle {

    List<Consumer<Integer>> onConfirmListeners = new ArrayList<>();

    public InputConfirmRectangle(int total) {
        val input = (Input) new Input()
                .setFilter(Input.NUMBERS_FILTER)
                .setScale(new V3(1.05, 1.05))
                .setSize(new V3(250, 35))
                .setOriginAndAlign(Relative.LEFT);

        val confirmButton = (Button) new Button("\uE0EB", ButtonColor.GREEN)
                .setActive(false)
                .setPlaySound(true)
                .setScale(new V3(1.1, 1.1))
                .setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.RIGHT);

        input.setPlaceHolder(I18n.of("beeswarm.util.amountscreen", Utils.formatNumber(total)))
                .setEnabled(true);
        input.onTextChange((e, text) -> {
            val empty = text.isEmpty();
            if (text.startsWith("0")) e.setText("1");
            if (!empty && Integer.parseInt(text) > total)
                e.setText(String.valueOf(total));

            confirmButton.setActive(!empty);
        });

        confirmButton.onLeftClick(e -> {
            val amount = Integer.parseInt(input.getText());
            for (val consumer : onConfirmListeners)
                consumer.accept(amount);
        });

        setSize(new V3(320, 35));
        setColor(Palette.WHITE.alpha(0));
        addChild(input, confirmButton);
    }

    public void onConfirm(Consumer<Integer> consumer) {
        onConfirmListeners.add(consumer);
    }

}
