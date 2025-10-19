package dev.matswuuu.beeswarm.util.number;

import lombok.Value;
import lombok.experimental.Accessors;

import java.util.Random;

@Accessors(fluent = true)
@Value
public class FloatRange {

    float min;
    float max;

    public float random() {
        return min == max ? min : new Random().nextFloat(min, max);
    }

    public FloatRange multiply(float multiplier) {
        return new FloatRange(min * multiplier, max * multiplier);
    }

}
