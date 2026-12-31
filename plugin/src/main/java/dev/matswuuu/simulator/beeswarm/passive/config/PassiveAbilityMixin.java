package dev.matswuuu.simulator.beeswarm.passive.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.simulator.beeswarm.passive.GatherWalkPassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.GooTrailPassiveAbility;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = GatherWalkPassiveAbility.class, name = GatherWalkPassiveAbility.TYPE),
        @JsonSubTypes.Type(value = GooTrailPassiveAbility.class, name = GooTrailPassiveAbility.TYPE)
})
public abstract class PassiveAbilityMixin {

}
