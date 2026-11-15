package dev.matswuuu.simulator.beeswarm.passive.listener;

import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.passive.GatherWalkPassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.block.Block;

/**
 * Collects up to {@link GatherWalkPassiveAbility#getGatherAmount() gatherAmount} pollen from the
 * flower the player steps on.
 */
public class GatherWalkPassiveAbilityListener extends PassiveAbilityMoveListener<GatherWalkPassiveAbility> {

    private final FieldService fieldService;
    private final FlowerService flowerService;

    public GatherWalkPassiveAbilityListener(FieldService fieldService, FlowerService flowerService) {
        super(GatherWalkPassiveAbility.class);
        this.fieldService = fieldService;
        this.flowerService = flowerService;
    }

    @Override
    protected void apply(BeeSwarmPlayer simulatorPlayer, Block standingBlock, GatherWalkPassiveAbility ability) {
        fieldService.getFieldFlower(standingBlock)
                .ifPresent(flower -> flowerService.collectFlower(simulatorPlayer, flower, ability.getGatherAmount()));
    }

}
