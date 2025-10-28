package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.Value;

@Value
public class GivenReward {

    String name;
    double amount;
    TypableObject data;

}
