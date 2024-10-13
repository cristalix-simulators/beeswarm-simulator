package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import sun.security.krb5.internal.PAData;

public class GlossaryBeeElement extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-element";

    public void addAbility(AbstractElement<?> element) {
        getElementById("abilities-layout").addChild(element);
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeElement());
    }

    public static class DescriptionElement extends Container {

        public DescriptionElement(String key, Object value) {
            val keyText = new Text(key)
                    .setColor(Palette2.TEXT_GRAY.alpha(0.86))
                    .setPos(new V3(10, 0))
                    .setOriginAndAlign(Relative.LEFT);
            val valueText = new Text(String.valueOf(value))
                    .setColor(Palette.GREEN_DARK.alpha(0.62))
                    .setPos(new V3(-10, 0))
                    .setOriginAndAlign(Relative.RIGHT);

            setSize(new V3(372, keyText.getSize().getY()));
            addChild(keyText, valueText);
        }

    }

}
