package dev.matswuuu.beeswarm.mod.reward;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Map;

public class RewardScreen extends AnimatedGuiScreen<VerticalLayout> {

    public RewardScreen(String title, Map<String, Long> reward) {
        val scroll = new HorizontalScrollView<>(HorizontalLayout.class);
        for (val e : reward.entrySet()) {
            val itemElement = getItemElement(e.getKey(), e.getValue());
            scroll.addChild(itemElement);
        }

        val titleText = new Text(title)
                .setScale(1.24)
                .setOriginAndAlign(Relative.TOP);
        rootElement = new VerticalLayout()
                .setSpacing(24)
                .addChild(titleText, scroll);

        val closeButton = new Button() // todo: add text 'закрыть'
                .setButtonColor(ButtonColor.RED)
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM);

        addChild(closeButton);
    }

    private Button getItemElement(String itemName, long itemAmount) {
        val amountText = new Text(String.format("num(%s)", itemAmount));
        amountText.setOriginAndAlign(Relative.CENTER)
                .addFormatter(NumberTextFormatter.numberFormatter(amountText));

        val textRectangle = new CarvedRectangle()
                .setOutline(0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val image = new Image(itemName)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        val itemNameText = new Text(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName))
                .setAutoSkip(106)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.BOTTOM);

        return new Button()
                .setButtonColor(ButtonColor.GREY_62)
                .setSize(new V3(110, 118))
                .addChild(image, textRectangle, itemNameText);
    }

}
