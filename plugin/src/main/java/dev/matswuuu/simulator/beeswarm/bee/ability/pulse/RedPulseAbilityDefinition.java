package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import lombok.ToString;

/**
 * A {@link PulseAbilityDefinition pulse} that hops between red bees.
 * <pre>
 * - type: red-pulse
 * </pre>
 */
@ToString(callSuper = true)
public class RedPulseAbilityDefinition extends PulseAbilityDefinition {

    @Override
    protected PulseAbility createAbility() {
        return new RedPulseAbility();
    }

}
