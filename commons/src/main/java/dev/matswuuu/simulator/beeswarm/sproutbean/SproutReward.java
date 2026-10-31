package dev.matswuuu.simulator.beeswarm.sproutbean;

import dev.matswuuu.simulator.random.BigNumberRange;
import lombok.Data;

@Data
public class SproutReward {

    /** Name of the item granted when this reward is rolled. */
    private String itemName;
    /**
     * Probability of rolling this reward, within [0, 1].
     */
    private double probability;
    /** Quantity range of the granted item. */
    private BigNumberRange quantity;

}
