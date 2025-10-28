package dev.matswuuu.beeswarm.util;

import java.util.Collections;
import java.util.List;

public interface Describable {

    String getLocalizedName();

    default String getDescription() {
        return "";
    }

    default List<List<String>> getCharacteristics() {
        return Collections.emptyList();
    }

}
