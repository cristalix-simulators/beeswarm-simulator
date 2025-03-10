package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeList;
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

    public double getAverageLevel(BeeList beeList) {
        var optionalDouble = beeList.stream()
                .filter(Objects::nonNull)
                .mapToInt(Bee::getLevel)
                .average();
        return optionalDouble.isPresent() ? optionalDouble.getAsDouble() : 0;
    }

}
