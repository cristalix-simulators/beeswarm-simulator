package org.matswuuu.utils.elements;

import lombok.Getter;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;
import ru.cristalix.i18n.I18n;

import java.util.function.BiConsumer;

public class AmountScreen extends GuiScreen {

    public AmountScreen(int total, BiConsumer<AbstractElement, Integer> onConfirm) {
        val input = (Input) new Input()
                .setFilter("0123456789")
                .setSize(new V3(250, 40))
                .setPos(new V3(0, 30))
                .setOrigin(Relative.TOP)
                .setAlign(Relative.TOP);
        input.setPlaceHolder(I18n.of("beeswarm.util.amountscreen", Utils.formatNumber(total)));
        input.onTextChange((e, text) -> {
            if (text.startsWith("0")) e.setText("1");
            if (!text.isEmpty() && Integer.parseInt(text) > total)
                e.setText(total == 0 ? "" : String.valueOf(total));
        });

        val confirmButton = new Button("beeswarm.util.confirm", ButtonColor.GREEN)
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

        val bgRectangle = new CarvedRectangle(2)
                .setSize(new V3(400, 150))
                .setColor(Palette.GREY_DARK.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(input, confirmButton);

        addChild(bgRectangle);
    }

}
