package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.Objects;

@UtilityClass
public class ObjectUtils {

    public long countNotNull(Collection<?> collection) {
        return collection.stream()
                .filter(Objects::nonNull)
                .count();
    }

}
