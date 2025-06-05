package dev.matswuuu.beeswarm.reward.configuration;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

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
