package dev.matswuuu.beeswarm.bear.other.brown;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BrownBearPattern {

    int fields;
    int coloredPollen;

}
