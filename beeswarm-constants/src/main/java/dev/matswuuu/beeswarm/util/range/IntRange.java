package dev.matswuuu.beeswarm.util.range;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Random;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class IntRange {

    int min;
    int max;

    public int getRandom() {
        return min == max ? min : new Random().nextInt(min, max);
    }

}
