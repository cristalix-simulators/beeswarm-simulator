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
    double min;
    double max;

}
