package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;

/**
 * Tells whether a bee is in the state of one {@link AbilitySpawnType}, so abilities of that type may
 * spawn.
 */
public interface AbilityStateProvider {

    AbilitySpawnType getSpawnType();

    /**
     * @return whether the bee living in the slot is in this provider's state at the tick
     */
    boolean isActive(BeeSwarm swarm, int slotId, int tick);

}
