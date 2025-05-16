package dev.matswuuu.beeswarm.mod.glossary.page;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.Map;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Rectangle;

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

    private CarvedRectangle getDescriptionElement(String key, Object value, boolean line) {
        val keyText = new Text(key)
                .setAutoSkip(180)
                .setColor(Palette2.TEXT_GRAY.alpha(0.86))
                .setOriginAndAlign(Relative.LEFT);
        val valueText = new Text(String.valueOf(value));
        valueText.setColor(Palette.GREEN_DARK_62)
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(valueText));

        return new CarvedRectangle()
                .setCarveSize(0)
                .setOutline(line ? 2 : 0)
                .setCarveOutlines(false, false, true, false)
                .setOutlineColor(Palette2.BROWN_MIDDLE)
                .setColor(Palette.WHITE_0)
                .setSize(new V3(372, keyText.getSize().getY() + 8))
                .addChild(keyText, valueText);
    }

    public void addCharacteristic(String key, Object value, boolean line) {
        val element = getDescriptionElement(key, value, line);
        characteristicsLayout.addChild(element);
    }

    public void setCharacteristics(Map<String, ?> characteristics, boolean line) {
        for (val e : characteristics.entrySet()) {
            addCharacteristic(e.getKey(), e.getValue(), line);
        }
    }

}
