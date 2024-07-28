package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.mob.enemymob.reward.AmuletReward;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BossMob extends AreaMob {

    ProbabilityMap<AmuletReward> amulets;

}
