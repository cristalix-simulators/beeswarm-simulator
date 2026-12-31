package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * Applies the abilities of one type when their owner collects a token of them.
 */
public interface BeeAbilityHandler<T extends BeeAbility> {

    /**
     * @param token the collected token, already despawned
     */
    void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<T> token);

    /**
     * Stops whatever the player's collected abilities still run, as when they leave the server.
     */
    default void stop(BeeSwarmPlayer simulatorPlayer) {
    }

}
