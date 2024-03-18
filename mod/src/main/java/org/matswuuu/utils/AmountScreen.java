package org.matswuuu.utils;

import lombok.Getter;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Getter
public class AmountScreen extends GuiScreen {
    public AmountScreen(int total, BiConsumer<AbstractElement, Integer> onConfirm) {
        val input = (Input) new Input()
                .setFilter("0123456789")
                .setSize(new V3(250, 40))
                .setPos(new V3(0, 30))
                .setOrigin(Relative.TOP)
                .setAlign(Relative.TOP);
        input.setPlaceHolder("Количество §c(" + total + ")");
        input.onTextChange((e, text) -> {
            if (text.startsWith("0")) e.setText("1");
            if (!text.isEmpty() && Integer.parseInt(text) > total)
                e.setText(String.valueOf(total));
        });

        val confirmButton = new Button("Подтвердить", ButtonColor.GREEN)
                .setOutline(0)
                .setSize(new V3(200, 35))
                .setPos(new V3(0, -25))
                .setOrigin(Relative.BOTTOM)
                .setAlign(Relative.BOTTOM);
        confirmButton.onLeftClick(e -> {
            if (input.getText().isEmpty()) return;
            onConfirm.accept(e, Integer.parseInt(input.getText()));
            close();
        });

        val closeText = new Text("\uE0EC")
                .setOriginAndAlign(Relative.CENTER)
                .setPos(new V3(3, 0))
                .setScale(new V3(1.1, 1.1));

        val closeButton = new Button(ButtonColor.RED)
                .setOutline(0)
                .setSize(new V3(30, 30))
                .setPos(new V3(-15, 15))
                .setTooltip("Закрыть")
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(closeText);
        closeButton.onLeftClick(e -> close());

        val bgRectangle = new CarvedRectangle(2)
                .setSize(new V3(400, 150))
                .setColor(Palette.GREY_DARK.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(input, confirmButton, closeButton);

        addChild(bgRectangle);
    }
}
