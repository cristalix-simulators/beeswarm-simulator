package dev.matswuuu.beeswarm.bubble.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.Set;

@JsonPayload
@Value
public class SpawnBubblesPayload {

    Set<BubbleData> bubbles;

    public record BubbleData(double[] pos, long removeTime) {

    }

}
