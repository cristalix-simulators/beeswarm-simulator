package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.mob.MobCombatService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;

/**
 * A bee attacks while it is on its way to, or striking, a mob.
 */
public class AttackingAbilityStateProvider implements AbilityStateProvider {

    private final MobCombatService mobCombatService;

    public AttackingAbilityStateProvider(MobCombatService mobCombatService) {
        this.mobCombatService = mobCombatService;
    }

    @Override
    public AbilitySpawnType getSpawnType() {
        return AbilitySpawnType.ATTACKING;
    }

    @Override
    public boolean isActive(BeeSwarm swarm, int slotId, int tick) {
        return mobCombatService.isAttacking(swarm, slotId);
    }

}
