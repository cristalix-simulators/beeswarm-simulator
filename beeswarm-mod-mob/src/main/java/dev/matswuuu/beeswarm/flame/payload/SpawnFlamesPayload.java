package dev.matswuuu.beeswarm.flame.payload;

import lombok.Value;

import java.util.Set;

@Value
public class SpawnFlamesPayload {

    Set<FlameData> flames;

    @Value
    public static class FlameData {

        double[] pos;
        long removeTime;

    }

}
