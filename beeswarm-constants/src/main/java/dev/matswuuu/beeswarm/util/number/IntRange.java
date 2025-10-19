package dev.matswuuu.beeswarm.util.number;

import lombok.Value;
import lombok.experimental.Accessors;

import java.util.Random;

@Accessors(fluent = true)
@Value
public class IntRange {

    int min;
    int max;

    public int random() {
        return min == max ? min : new Random().nextInt(min, max);
    }

}
