package dev.matswuuu.simulator.beeswarm.pollen;

import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;

/**
 * Takes the pollen of a harvest for itself before it reaches the player's bag, see
 * {@link PollenService#register(PollenInterceptor)}.
 */
public interface PollenInterceptor {

    /**
     * @param pollen the pollen harvested, with the player's stats and critical hit applied
     * @return whether the interceptor took the pollen, in which case none of it reaches the bag,
     * turns into honey or counts towards requirements
     */
    boolean intercept(BeeSwarmPlayer simulatorPlayer, Flower flower, BigNumber pollen);

}
