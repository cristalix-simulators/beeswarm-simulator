package dev.matswuuu.beeswarm.payload.bee.ability.triangulate;

import dev.matswuuu.beeswarm.util.V3;
import lombok.Value;

@Value
public class TriangulateActivatePayload {

    int beeIndex;
    V3 tokenPos;
    double duration;

}
