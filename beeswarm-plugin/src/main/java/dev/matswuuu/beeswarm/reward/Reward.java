package dev.matswuuu.beeswarm.reward;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;

@Builder
@Value
@RequiredArgsConstructor
public class Reward {

    String name;
    RewardType type;
    @Builder.Default
    int min = 1;
    @Builder.Default
    int max = 1;
    @Builder.Default
    double probability = 1;

}
