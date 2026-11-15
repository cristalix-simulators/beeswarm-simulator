package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A pulse that hops between the owner's red bees.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RedPulseAbility extends PulseAbility {

    public static final String TYPE = "red-pulse";

    public RedPulseAbility() {
        super(BeeColor.RED);
    }

}
