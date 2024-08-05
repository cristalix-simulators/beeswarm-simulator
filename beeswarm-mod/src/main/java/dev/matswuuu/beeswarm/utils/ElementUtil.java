package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.element.AbstractElement;

import java.util.Collection;

@UtilityClass
public class ElementUtil {

    public AbstractElement<?>[] collectionToArray(Collection<? extends AbstractElement<?>> collection) {
        return collection.toArray(new AbstractElement<?>[0]);
    }

}
