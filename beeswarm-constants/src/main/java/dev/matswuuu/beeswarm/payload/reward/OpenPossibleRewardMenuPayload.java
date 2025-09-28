package dev.matswuuu.beeswarm.payload.reward;

import lombok.Value;

import java.util.List;

@Value
public class OpenPossibleRewardMenuPayload {

    List<PossibleReward> rewards;

    @Value
    public static class PossibleReward {

        String texture;
        String localizedName;
        double min;
        double max;
        double probability;

    }

}
