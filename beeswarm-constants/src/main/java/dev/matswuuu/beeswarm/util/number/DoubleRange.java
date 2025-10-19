package dev.matswuuu.beeswarm.util.number;

import lombok.Value;
import lombok.experimental.Accessors;

import java.util.Random;

@Accessors(fluent = true)
@Value
public class DoubleRange {

    double min;
    double max;

    public double random() {
        return min == max ? min : new Random().nextDouble(min, max);
    }

}
