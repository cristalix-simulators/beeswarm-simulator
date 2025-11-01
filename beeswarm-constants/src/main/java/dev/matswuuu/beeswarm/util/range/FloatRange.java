package dev.matswuuu.beeswarm.util.range;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Random;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class FloatRange {

    float min;
    float max;

    public float getRandom() {
        return min == max ? min : new Random().nextFloat(min, max);
    }

    public FloatRange getMultiplied(float multiplier) {
        return new FloatRange(min * multiplier, max * multiplier);
    }

}
