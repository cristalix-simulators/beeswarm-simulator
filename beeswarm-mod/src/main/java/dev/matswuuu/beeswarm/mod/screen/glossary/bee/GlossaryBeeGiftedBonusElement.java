package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlossaryBeeGiftedBonusElement extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-gifted-bonus-element";

    public GlossaryBeeGiftedBonusElement setCharacteristics(List<String> characteristics) {
        val layout = getElementById("buffs-layout");
        for (val characteristic : characteristics) {
            val text = new Text(characteristic).setAutoSkip(330);
            layout.addChild(text);
        }

        setSizeY(32 + layout.getSize().getY());
        return this;
    }

    public GlossaryBeeGiftedBonusElement rescale() {
        setSizeY(32 + 20 + getElementById("buffs-layout").getSize().getY());
        return this;
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeGiftedBonusElement());
    }

}
