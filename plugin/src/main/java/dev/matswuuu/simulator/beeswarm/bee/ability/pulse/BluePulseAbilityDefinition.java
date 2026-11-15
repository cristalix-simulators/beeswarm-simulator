package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import lombok.ToString;

/**
 * A {@link PulseAbilityDefinition pulse} that hops between blue bees.
 * <pre>
 * - type: blue-pulse
 * </pre>
 */
@ToString(callSuper = true)
public class BluePulseAbilityDefinition extends PulseAbilityDefinition {

    @Override
    protected PulseAbility createAbility() {
        return new BluePulseAbility();
    }

}
