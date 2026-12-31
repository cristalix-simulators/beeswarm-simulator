package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A pulse that hops between the owner's blue bees.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BluePulseAbility extends PulseAbility {

    public static final String TYPE = "blue-pulse";

    public BluePulseAbility() {
        super(BeeColor.BLUE);
    }

}
