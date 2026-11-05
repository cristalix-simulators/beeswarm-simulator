package dev.matswuuu.simulator.beeswarm.bee.ability.bomb;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.particle.data.shape.ParticleShape;
import gg.cristalix.wada.component.particle.data.shape.ShapeEffect;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * Collects the flowers of the bomb's {@link BombAbility#getCollectPattern() pattern} around the
 * block the owner stands in, each one at the share of its {@link BombAbility#getFlowerColors() color}.
 * The pattern is not rotated with the owner's facing. A shockwave as wide as the pattern plays at the
 * token, seen by the owner only.
 */
public class BombAbilityHandler implements BeeAbilityHandler<BombAbility> {

    private static final double BLOCK_HALF_WIDTH = 0.5;

    private final FieldService fieldService;
    private final FlowerService flowerService;

    public BombAbilityHandler(FieldService fieldService, FlowerService flowerService) {
        this.fieldService = fieldService;
        this.flowerService = flowerService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<BombAbility> token) {
        BombAbility ability = token.getAbility();
        Player player = simulatorPlayer.getPlayer();
        Block standingBlock = player.getLocation().getBlock();
        for (double[] offset : ability.getCollectPattern().getBlockOffsets()) {
            Block relative = standingBlock.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative)
                    .ifPresent(flower -> collect(simulatorPlayer, flower, ability));
        }

        ShapeEffect shockwave = ParticleShape.SHOCKWAVE.create()
                .radius(getRadius(ability.getCollectPattern()));
        Wada.get().getParticleManager().play(shockwave, token.getLocation(), player);
    }

    /**
     * @return the distance from the pattern's origin to the far edge of its farthest block
     */
    private static double getRadius(CollectPattern pattern) {
        double radius = 0;
        for (double[] offset : pattern.getBlockOffsets()) {
            radius = Math.max(radius, Math.hypot(offset[0], offset[1]));
        }
        return radius + BLOCK_HALF_WIDTH;
    }

    private void collect(BeeSwarmPlayer simulatorPlayer, Flower flower, BombAbility ability) {
        Double share = ability.getFlowerColors().get(flower.getColor());
        if (share == null || share <= 0) return;

        flowerService.collectFlower(simulatorPlayer, flower, null, share);
    }

}
