package dev.matswuuu.beeswarm.utils;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.element.AbstractElement;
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

}
