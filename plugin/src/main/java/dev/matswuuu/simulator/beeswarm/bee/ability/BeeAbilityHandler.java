package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * Applies the abilities of one type when their owner collects a token of them.
 */
public interface BeeAbilityHandler<T extends BeeAbility> {

    /**
     * @param bee the bee that spawned the token
     */
    void onCollect(BeeSwarmPlayer simulatorPlayer, Bee bee, T ability);

}
