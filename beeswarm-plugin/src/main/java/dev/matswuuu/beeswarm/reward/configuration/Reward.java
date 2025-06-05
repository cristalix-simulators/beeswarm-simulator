package dev.matswuuu.beeswarm.reward.configuration;

import dev.matswuuu.beeswarm.reward.RewardType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Reward extends AbstractReward {

    RewardType type;
    int min;
    int max;

    // Default values
    // Lombok @Builder.Default doesn't work

    public int getMin() {
        return Math.max(1, min);
    }

    public int getMax() {
        return Math.max(1, max);
    }

}
