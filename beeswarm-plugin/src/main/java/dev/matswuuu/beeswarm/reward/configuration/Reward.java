package dev.matswuuu.beeswarm.reward.configuration;

import dev.matswuuu.beeswarm.reward.RewardType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Reward extends AbstractReward {

    RewardType type;
    double min;
    double max;

}
