package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonObject;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;

@UtilityClass
public class ElementUtil {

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

    public V3 updateButtonSize(Button button) {
        val text = button.getText();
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
