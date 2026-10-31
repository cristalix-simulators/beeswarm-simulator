package dev.matswuuu.simulator.beeswarm.sproutbean;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;

@Data
public class SproutReward {

    /** Name of the item granted when this reward is rolled. */
    private String itemName;
    /**
     * Probability of rolling this reward, within [0, 1].
     */
    private double probability;
    /** Quantity of the granted item. */
    private BigNumber quantity;

}
