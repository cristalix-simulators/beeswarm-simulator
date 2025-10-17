package dev.matswuuu.beeswarm.bee.ability.listener.triangulate;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;

import java.util.UUID;

public interface TriangulateManager {

    void update();

    TriangleData getTriangleData(UUID playerId, int beeIndex);

    void collect(User gamePlayer, TriangleData triangleData,
                 int beeIndex, V3 beePos);

}
