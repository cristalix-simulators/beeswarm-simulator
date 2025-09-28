package dev.matswuuu.beeswarm.utils.number;

import org.apache.commons.lang3.RandomUtils;

public record IntRange(int min, int max) {

    public int random() {
        return RandomUtils.nextInt(min, max);
    }

}
