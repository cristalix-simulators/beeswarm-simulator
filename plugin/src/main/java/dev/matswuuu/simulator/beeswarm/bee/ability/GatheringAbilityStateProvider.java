package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;

/**
 * A bee gathers while its flight holds it on a flower.
 */
public class GatheringAbilityStateProvider implements AbilityStateProvider {

    @Override
    public AbilitySpawnType getSpawnType() {
        return AbilitySpawnType.GATHERING;
    }

    @Override
    public boolean isActive(BeeSwarm swarm, int slotId, int tick) {
        return swarm.getFlight(slotId)
                .map(flight -> flight.isGathering(tick))
                .orElse(false);
    }

}
