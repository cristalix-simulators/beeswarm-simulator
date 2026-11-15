package dev.matswuuu.simulator.beeswarm.passive;

import java.util.Optional;

public interface PassiveAbilityHolder {

    Optional<PassiveAbility> getPassiveAbility(String abilityName);

}
