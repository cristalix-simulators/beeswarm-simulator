package dev.matswuuu.beeswarm.mod.utils;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractButton;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.math.V3;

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
