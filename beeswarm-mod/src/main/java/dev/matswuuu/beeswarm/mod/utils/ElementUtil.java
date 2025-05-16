package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;

@UtilityClass
public class ElementUtil {

    public AbstractElement<?>[] collectionToArray(Collection<? extends AbstractElement<?>> collection) {
        return collection.toArray(new AbstractElement<?>[0]);
    }

    public V3 updateButtonSize(AbstractButton<?> button) {
        val text = button.getTextElement();
        button.setSize(new V3(32 + text.getSize().getX(), 38 + (text.getLines().length - 1) * 12));
        return button.getSize();
    }

}
