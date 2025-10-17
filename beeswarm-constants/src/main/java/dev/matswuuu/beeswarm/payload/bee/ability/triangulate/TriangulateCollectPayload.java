package dev.matswuuu.beeswarm.payload.bee.ability.triangulate;

import dev.matswuuu.beeswarm.util.V3;
import lombok.Value;

@Value
public class TriangulateCollectPayload {

    int beeIndex;
    V3 beePos;

}
