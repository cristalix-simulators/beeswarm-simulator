package dev.matswuuu.beeswarm.payload.passive;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.passive.PassiveAbilityData;
import lombok.Value;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

@Value
public class PassiveAbilityUpdatePayload {

    Set<PassiveAbility> removePassives;
    Map<PassiveAbility, PassiveAbilityData> addPassives;

    public PassiveAbilityUpdatePayload(Set<PassiveAbility> removePassives,
                                       Map<PassiveAbility, PassiveAbilityData> addPassives) {
        this.addPassives = addPassives;
        this.removePassives = removePassives;
    }

    public PassiveAbilityUpdatePayload(Map<PassiveAbility, PassiveAbilityData> addPassives) {
        this.removePassives = Collections.emptySet();
        this.addPassives = addPassives;
    }

}
