package dev.matswuuu.beeswarm.bee.ability.listener.triangulation;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;

import java.util.UUID;

public interface TriangulationManager {

    void update();

    TriangulationData getTriangleData(UUID playerId, int beeIndex);

    void collect(User gamePlayer, TriangulationData triangulationData,
                 int beeIndex, V3 beePos);

}
