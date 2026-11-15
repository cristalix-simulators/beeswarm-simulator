package dev.matswuuu.simulator.beeswarm.passive.listener;

import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooService;
import dev.matswuuu.simulator.beeswarm.passive.GooTrailPassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.block.Block;

/**
 * Covers the flowers in the ability's {@link GooTrailPassiveAbility#getCollectPattern() pattern}
 * around the block the player steps into with goo for
 * {@link GooTrailPassiveAbility#getLifetime() lifetime}.
 */
public class GooTrailPassiveAbilityListener extends PassiveAbilityMoveListener<GooTrailPassiveAbility> {

    private final FieldService fieldService;
    private final GooService gooService;

    public GooTrailPassiveAbilityListener(FieldService fieldService, GooService gooService) {
        super(GooTrailPassiveAbility.class);
        this.fieldService = fieldService;
        this.gooService = gooService;
    }

    @Override
    protected void apply(BeeSwarmPlayer simulatorPlayer, Block standingBlock, GooTrailPassiveAbility ability) {
        for (double[] offset : ability.getCollectPattern().getBlockOffsets()) {
            Block relative = standingBlock.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative)
                    .ifPresent(flower -> gooService.cover(flower, ability.getLifetime()));
        }
    }

}
