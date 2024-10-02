package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import lombok.val;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;

import java.util.List;

public class GlossaryBeeGiftedBonusElement extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-gifted-bonus-element";

    public void setCharacteristics(List<String> characteristics) {
        val characteristicsText = getElementById("characteristics-text", Text.class);
        characteristicsText.setValue(characteristics);
        setSizeY(32 + characteristicsText.getSize().getY());
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeGiftedBonusElement());
    }

}
