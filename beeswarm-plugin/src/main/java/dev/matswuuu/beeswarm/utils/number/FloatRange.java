package dev.matswuuu.beeswarm.utils.number;

import org.apache.commons.lang3.RandomUtils;

public record FloatRange(float min, float max) {

    public float random() {
        return RandomUtils.nextFloat(min, max);
    }

}
