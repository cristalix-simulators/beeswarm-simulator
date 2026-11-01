package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;

/**
 * Idling abilities spawn whatever the bee is doing.
 */
public class IdlingAbilityStateProvider implements AbilityStateProvider {

    @Override
    public AbilitySpawnType getSpawnType() {
        return AbilitySpawnType.IDLING;
    }

    @Override
    public boolean isActive(BeeSwarm swarm, int slotId, int tick) {
        return true;
    }

}
