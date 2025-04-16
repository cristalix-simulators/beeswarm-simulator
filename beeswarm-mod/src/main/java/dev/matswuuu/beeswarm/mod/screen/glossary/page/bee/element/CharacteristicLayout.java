package dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.element;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class CharacteristicLayout extends VerticalLayout {

    AbstractLayout<?> characteristicsLayout;

    public CharacteristicLayout(String title) {
        val nameText = new Text(title)
                .setBold(true)
                .setUpperCase(true)
                .setPos(new V3(14, 8));
        val nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setSize(new V3(400, 32))
                .setColor(Palette.YELLOW)
                .addChild(nameText);

        characteristicsLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(8);

        setOutlineColor(Palette2.BROWN);
        addChild(nameCarved, characteristicsLayout);
    }

    private Container getDescriptionElement(String key, Object value) {
        val keyText = new Text(key)
                .setColor(Palette2.TEXT_GRAY.alpha(0.86))
                .setOriginAndAlign(Relative.LEFT);
        val valueText = new Text(String.valueOf(value));
        valueText.setColor(Palette.GREEN_DARK_62)
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(valueText));
        return new Container()
                .setSize(new V3(372, keyText.getSize().getY()))
                .addChild(keyText, valueText);
    }

    public void setCharacteristics(Map<String, ?> characteristics) {
        for (val e : characteristics.entrySet()) {
            val element = getDescriptionElement(e.getKey(), e.getValue());
            characteristicsLayout.addChild(element);
        }
    }

}
