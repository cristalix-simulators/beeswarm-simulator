package dev.matswuuu.beeswarm.reward;

import lombok.RequiredArgsConstructor;
import lombok.Value;

@Value
@RequiredArgsConstructor
public class Reward {

    String name;
    RewardType type;
    int min = 1;
    int max = 1;
    double probability = 1;

}
