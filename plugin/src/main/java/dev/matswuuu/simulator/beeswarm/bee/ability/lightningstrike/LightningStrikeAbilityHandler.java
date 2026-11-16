package dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.particle.IParticleManager;
import gg.cristalix.wada.component.particle.data.SpawnZone;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import gg.cristalix.wada.component.particle.data.shape.ParticleShape;
import gg.cristalix.wada.component.particle.data.shape.ShapeEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Set;

/**
 * Strikes lightning at the collected token: every alive field flower of the
 * {@link LightningStrikeAbility#getCollectPattern() pattern} around the block the token lies in is
 * collected, of any color. Each flower gives its harvest value, capped at
 * {@link LightningStrikeAbility#getPollenAmount(int) the pollen amount} of the token's bee level, as
 * the owner's tool caps it. The pattern is not rotated with the owner's facing.
 *
 * <p>The lightning strikes where the token lies, not where the owner stands, so a token collected
 * from afar, by a token link or an electric field, strikes its own spot. A lightning bolt, a
 * shockwave as wide as the pattern and electric sparks play there, seen by the owner only.
 */
public class LightningStrikeAbilityHandler implements BeeAbilityHandler<LightningStrikeAbility> {

    private static final double BLOCK_HALF_WIDTH = 0.5;
    private static final double LIGHTNING_HEIGHT = 24;
    private static final int LIGHTNING_DURATION_TICKS = 10;
    private static final int SPARKS_PER_BLOCK = 4;

    private final FieldService fieldService;
    private final FlowerService flowerService;

    public LightningStrikeAbilityHandler(FieldService fieldService, FlowerService flowerService) {
        this.fieldService = fieldService;
        this.flowerService = flowerService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<LightningStrikeAbility> token) {
        Player player = simulatorPlayer.getPlayer();

        LightningStrikeAbility ability = token.getAbility();
        BigNumber gatherAmount = ability.getPollenAmount(token.getBee().getLevel());
        Block center = token.getLocation().getBlock();
        Set<double[]> offsets = ability.getCollectPattern().getBlockOffsets();
        for (double[] offset : offsets) {
            Block relative = center.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative)
                    .ifPresent(flower -> flowerService.collectFlower(simulatorPlayer, flower, gatherAmount));
        }

        playEffects(player, center.getLocation().add(BLOCK_HALF_WIDTH, 0, BLOCK_HALF_WIDTH), getRadius(offsets));
    }

    private static void playEffects(Player player, Location location, double radius) {
        IParticleManager particleManager = Wada.get().getParticleManager();
        ShapeEffect lightning = ParticleShape.LIGHTNING_STRIKE.create()
                .color(Palette.BLUE_LIGHT, Palette.WHITE)
                .height(LIGHTNING_HEIGHT)
                .durationTicks(LIGHTNING_DURATION_TICKS);
        particleManager.play(lightning, location, player);

        ShapeEffect shockwave = ParticleShape.SHOCKWAVE.create()
                .color(Palette.BLUE_LIGHT)
                .radius(radius);
        particleManager.play(shockwave, location, player);

        int sparks = Math.max(1, (int) Math.ceil(radius * SPARKS_PER_BLOCK));
        particleManager.spawn(WadaParticle.ELECTRIC, location, sparks, SpawnZone.circle(radius), player);
    }

    /**
     * @return the distance from the pattern's origin to the far edge of its farthest block
     */
    private static double getRadius(Set<double[]> offsets) {
        double radius = 0;
        for (double[] offset : offsets) {
            radius = Math.max(radius, Math.hypot(offset[0], offset[1]));
        }
        return radius + BLOCK_HALF_WIDTH;
    }

}
