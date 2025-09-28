package dev.matswuuu.beeswarm.utils.number;

import org.apache.commons.lang3.RandomUtils;

public record DoubleRange(double min, double max) {

    public double random() {
        return RandomUtils.nextDouble(min, max);
    }

}
