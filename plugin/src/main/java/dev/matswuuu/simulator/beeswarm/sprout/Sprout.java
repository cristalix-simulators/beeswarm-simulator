package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class Sprout {

    /** Rewards rolled when the sprout is destroyed. */
    private Set<SproutReward> rewards = new HashSet<>();
    /** Remaining health of the sprout. */
    private BigNumber health;
    /** Epoch millis at which the sprout is removed. */
    private long removeTimeMillis;

}
