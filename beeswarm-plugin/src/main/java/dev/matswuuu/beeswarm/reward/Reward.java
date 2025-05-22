package dev.matswuuu.beeswarm.reward;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
@Value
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
