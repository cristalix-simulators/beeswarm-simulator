package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import lombok.val;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Mask;

public class GlossaryBeeElement extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-element";

    public void addAbility(AbstractElement<?> element) {
        getElementById("abilities-layout").addChild(element);
    }

    public void rescale() {
        val y = getElementById("name-carved").getSize().getY() +
                14 +
                getElementById("characteristics-layout").getSize().getY() +
                14 +
                getElementById("abilities-layout").getSize().getY();
        setSizeY(y);
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeElement());
    }

}
