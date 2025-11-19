package dev.matswuuu.beeswarm.payload.bee.ability.mark;

import dev.matswuuu.beeswarm.util.V3;
import lombok.Value;

@Value
public class MarkAddPayload {

    V3 location;
    double size;
    String modelPath;
    long lifetime;

}
