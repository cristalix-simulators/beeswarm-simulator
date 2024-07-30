package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.mob.enemymob.deserializer.ProbabilityAmuletMapDeserializer;
import dev.matswuuu.beeswarm.mob.enemymob.deserializer.ProbabilityItemMapDeserializer;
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

    @JsonDeserialize(using = ProbabilityAmuletMapDeserializer.class)
    ProbabilityMap<AmuletReward> amulets;

}
