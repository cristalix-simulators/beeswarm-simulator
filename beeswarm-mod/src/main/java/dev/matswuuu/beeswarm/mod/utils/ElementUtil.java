package dev.matswuuu.beeswarm.mod.utils;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractButton;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;

@UtilityClass
public class ElementUtil {

    public final Text LOADING_ELEMENT = new Text()
            .setScale(1.24);

    static {

        Animation.play(LOADING_ELEMENT, "loading", 0.5, (e, progress) -> {})
                .onComplete(e -> {
                    var text = e.getValue();
                    text = text.length() == 3 ? "" : text + ".";
                    e.setValue(text);
                })
                .setRepeat(true);
    }

    public AbstractElement<?>[] collectionToArray(Collection<? extends AbstractElement<?>> collection) {
        return collection.toArray(new AbstractElement<?>[0]);
    }

    public V3 boundingBoxToV3(AxisAlignedBB bb) {
        return new V3(
                Math.abs(bb.getMinX()) + bb.getMaxX(),
                Math.abs(bb.getMinY()) + bb.getMaxY(),
                Math.abs(bb.getMinZ()) + bb.getMaxZ()
        );
    }

    public V3 updateButtonSize(AbstractButton<?> button) {
        val text = button.getTextElement();
        button.setSize(new V3(32 + text.getSize().getX(), 38 + (text.getLines().length - 1) * 12));
        return button.getSize();
    }

    public V3 updateButtonSize(AbstractElement<?> parent, String id) {
        return updateButtonSize(parent.getElementById(id, Button.class));
    }

    public V3 getMaxV3ByX(V3 first, V3 second) {
        return first.getX() > second.getX() ? first : second;
    }

    public V3 getMaxV3ByY(V3 first, V3 second) {
        return first.getY() > second.getY() ? first : second;
    }

    public V3 getMaxV3ByZ(V3 first, V3 second) {
        return first.getZ() > second.getZ() ? first : second;
    }

}
