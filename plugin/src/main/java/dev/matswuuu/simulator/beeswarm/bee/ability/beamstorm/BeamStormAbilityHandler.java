package dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.particle.IParticleManager;
import gg.cristalix.wada.component.particle.data.SpawnZone;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import gg.cristalix.wada.component.particle.data.shape.ParticleShape;
import gg.cristalix.wada.component.particle.data.shape.ShapeEffect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Runs a storm of {@link BeamStormAbility#getBeamCount() beamCount} beams on the main thread, one
 * every {@link BeamStormAbility#getBeamInterval() beamInterval}, the first one on the next tick.
 *
 * <p>Each beam strikes a random alive flower of a {@link BeamStormAbility#getFlowerColors() listed
 * color} anywhere on the field the owner collected the token on, even after the owner leaves it.
 * Collecting the token off a field does nothing. A beam collects the
 * {@link BeamStormAbility#getCollectPattern() pattern} around the flower it hits, each flower at the
 * share of its color. A beam with no such flower on the field is spent without striking. A beam and a
 * shine play at the hit flower, seen by the owner only.
 *
 * <p>Storms of one owner run side by side and stop when the owner leaves.
 */
public class BeamStormAbilityHandler implements BeeAbilityHandler<BeamStormAbility> {

    private static final double BLOCK_HALF_WIDTH = 0.5;

    private final Plugin plugin;
    private final FieldService fieldService;
    private final FlowerService flowerService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = owner id
     */
    private final Map<UUID, List<BeamStorm>> storms = new HashMap<>();

    public BeamStormAbilityHandler(Plugin plugin, FieldService fieldService, FlowerService flowerService) {
        this.plugin = plugin;
        this.fieldService = fieldService;
        this.flowerService = flowerService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<BeamStormAbility> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        Field field = fieldService.getFieldAt(player.getLocation()).orElse(null);
        if (field == null) return;

        BeamStormAbility ability = token.getAbility();
        BeamStorm storm = new BeamStorm(simulatorPlayer, ability, field);
        storms.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>()).add(storm);
        long ticks = Math.max(1, Math.ceilDiv(ability.getBeamInterval().toMillis(), 50));
        storm.task = Bukkit.getScheduler().runTaskTimer(plugin, storm, 1, ticks);
    }

    @Override
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        List<BeamStorm> ownerStorms = storms.remove(simulatorPlayer.getId());
        if (ownerStorms == null) return;
        ownerStorms.forEach(storm -> storm.task.cancel());
    }

    private void strike(BeeSwarmPlayer simulatorPlayer, Player player, BeamStormAbility ability, Field field) {
        Flower target = pickTarget(field, ability);
        if (target == null) return;

        Block targetBlock = target.getBlock();
        for (double[] offset : ability.getCollectPattern().getBlockOffsets()) {
            Block relative = targetBlock.getRelative((int) offset[0], 0, (int) offset[1]);
            fieldService.getFieldFlower(relative)
                    .ifPresent(flower -> collect(simulatorPlayer, flower, ability));
        }

        Location location = targetBlock.getLocation().add(BLOCK_HALF_WIDTH, 0, BLOCK_HALF_WIDTH);
        ShapeEffect effect = ParticleShape.BEAM.create()
                .color(Palette.YELLOW)
                .height(256)
                .speed(1.5)
                .density(0.7)
                .durationTicks((int) (ability.getBeamInterval().toMillis() / 50));
        Wada.get().getParticleManager().play(effect, location, player);
    }

    /**
     * @return a random alive flower of a listed color of the field, or {@code null} if there is none
     */
    private Flower pickTarget(Field field, BeamStormAbility ability) {
        List<Flower> candidates = new ArrayList<>();
        for (Flower flower : field.getFlowers().values()) {
            if (flower.isAlive() && getShare(flower, ability) > 0) {
                candidates.add(flower);
            }
        }
        return candidates.isEmpty() ? null : candidates.get(random.nextInt(candidates.size()));
    }

    private void collect(BeeSwarmPlayer simulatorPlayer, Flower flower, BeamStormAbility ability) {
        double share = getShare(flower, ability);
        if (share <= 0) return;

        flowerService.collectFlower(simulatorPlayer, flower, null, share);
    }

    private static double getShare(Flower flower, BeamStormAbility ability) {
        Double share = ability.getFlowerColors().get(flower.getColor());
        return share == null ? 0 : share;
    }

    private void finish(BeamStorm storm) {
        storm.task.cancel();
        UUID ownerId = storm.simulatorPlayer.getId();
        List<BeamStorm> ownerStorms = storms.get(ownerId);
        if (ownerStorms == null) return;

        ownerStorms.remove(storm);
        if (ownerStorms.isEmpty()) {
            storms.remove(ownerId);
        }
    }

    private class BeamStorm implements Runnable {

        private final BeeSwarmPlayer simulatorPlayer;
        private final BeamStormAbility ability;
        /**
         * The field the token was collected on, which every beam strikes.
         */
        private final Field field;
        private int beamsLeft;
        private BukkitTask task;

        private BeamStorm(BeeSwarmPlayer simulatorPlayer, BeamStormAbility ability, Field field) {
            this.simulatorPlayer = simulatorPlayer;
            this.ability = ability;
            this.field = field;
            this.beamsLeft = ability.getBeamCount();
        }

        @Override
        public void run() {
            Player player = simulatorPlayer.getPlayer();
            if (player == null || !player.isOnline()) {
                finish(this);
                return;
            }

            beamsLeft--;
            try {
                strike(simulatorPlayer, player, ability, field);
            } finally {
                if (beamsLeft <= 0) {
                    finish(this);
                }
            }
        }

    }

}
