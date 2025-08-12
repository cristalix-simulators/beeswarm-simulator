package dev.matswuuu.beeswarm.reward.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbstractReward {

    String clazz = "default";

    String name;
    double probability;

    public double getProbability() {
        return probability == 0 ? 1 : probability;
    }

}
