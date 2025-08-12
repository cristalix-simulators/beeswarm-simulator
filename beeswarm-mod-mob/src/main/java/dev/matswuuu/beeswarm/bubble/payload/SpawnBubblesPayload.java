package dev.matswuuu.beeswarm.bubble.payload;

import lombok.Value;

import java.util.Set;

@Value
public class SpawnBubblesPayload {

    Set<BubbleData> bubbles;

    @Value
    public static class BubbleData {

        double[] pos;
        long removeTime;

    }

}
