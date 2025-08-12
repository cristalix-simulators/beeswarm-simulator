package dev.matswuuu.beeswarm.flame.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.Set;

@JsonPayload
@Value
public class SpawnFlamesPayload {

    Set<FlameData> flames;

    public record FlameData(double[] pos, long removeTime) {

    }

}
