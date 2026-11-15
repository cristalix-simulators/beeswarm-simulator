package dev.matswuuu.simulator.beeswarm.flower.state.goo;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.flower.state.FlowerState;
import dev.matswuuu.simulator.beeswarm.gumdrop.GumdropDrop;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.particle.data.CustomEffect;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;

/**
 * Covers the flowers of a field with goo, in irregular blobs. Runs on the main thread.
 *
 * <p>A blob is spawned either directly, or where a gumdrop lands. A gumdrop is a Wada particle falling
 * onto a random flower within {@link GumdropDrop#getSpreadRadius() spreadRadius} of the player;
 * gumdrops of one drop land on distinct flowers while there are enough of them.
 *
 * <p>When a blob spawns, a splash plays and every flower of the field in an irregular blob around the
 * center flower gets a {@link GooFlowerState}. A flower whose goo already lasts longer keeps it.
 *
 * <p>Only the player sees the gumdrops and splashes, though everyone sees the goo. Gumdrops keep
 * falling and spread their goo after their player leaves, unseen.
 */
public class GooService {

    private static final double BLOCK_HALF_WIDTH = 0.5;
    /**
     * Ticks a landed gumdrop rests on the ground before it disappears, so a client that falls
     * slightly slower does not drop it in mid-air.
     */
    private static final int REST_TICKS = 2;
    /**
     * A goo blob is a core disc with a few lobe discs around it, sized as shares of the blob radius
     * so that no lobe reaches past it.
     */
    private static final double CORE_RADIUS_SHARE = 0.65;
    private static final int MIN_LOBES = 3;
    private static final int MAX_LOBES = 5;
    private static final double MIN_LOBE_DISTANCE_SHARE = 0.35;
    private static final double MAX_LOBE_DISTANCE_SHARE = 0.55;
    private static final double MIN_LOBE_RADIUS_SHARE = 0.35;
    private static final double MAX_LOBE_RADIUS_SHARE = 0.45;

    private final Plugin plugin;
    private final FlowerService flowerService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();

    public GooService(Plugin plugin, FlowerService flowerService) {
        this.plugin = plugin;
        this.flowerService = flowerService;
    }

    /**
     * Drops gumdrops on the field around the online player, one every
     * {@link GumdropDrop#getDropInterval() dropInterval}, the first one on the next tick.
     */
    public void drop(BeeSwarmPlayer simulatorPlayer, Field field, GumdropDrop drop) {
        List<Flower> targets = pickTargets(simulatorPlayer.getPlayer().getLocation(), field,
                drop.getCount(), drop.getSpreadRadius());
        long fallTicks = TimeUtils.toTicks(drop.getFallTime());
        long intervalTicks = TimeUtils.toTicks(drop.getDropInterval());
        for (int i = 0; i < targets.size(); i++) {
            Flower target = targets.get(i);
            Bukkit.getScheduler().runTaskLater(plugin,
                    () -> fall(simulatorPlayer, target, field, drop, fallTicks), i * intervalTicks);
        }
    }

    /**
     * Spawns a goo blob at once around the flower of the field nearest to the origin.
     *
     * @param splashParticle played at the blob's center, seen by the player only
     */
    public void spawnBlob(BeeSwarmPlayer simulatorPlayer, Field field, Location origin,
                          double blobRadius, Duration gooDuration, WadaParticle splashParticle) {
        Flower center = getNearest(origin, field);
        if (center == null) return;

        spawnBlob(simulatorPlayer, center, field, blobRadius, gooDuration, splashParticle);
    }

    /**
     * @return {@code count} flowers of the field within {@code radius} of the origin, distinct while
     * there are enough, or the flower nearest to the origin when none is that close
     */
    private List<Flower> pickTargets(Location origin, Field field, int count, double radius) {
        double radiusSquared = radius * radius;
        List<Flower> candidates = new ArrayList<>();
        for (Flower flower : field.getFlowers().values()) {
            if (horizontalDistanceSquared(origin, flower.getBlock()) <= radiusSquared) {
                candidates.add(flower);
            }
        }
        if (candidates.isEmpty()) {
            Flower nearest = getNearest(origin, field);
            if (nearest == null) return List.of();

            candidates.add(nearest);
        }

        Collections.shuffle(candidates, random);
        List<Flower> targets = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            targets.add(candidates.get(i % candidates.size()));
        }
        return targets;
    }

    /**
     * @return the flower of the field nearest to the origin, or {@code null} if the field has none
     */
    private static Flower getNearest(Location origin, Field field) {
        Flower nearest = null;
        double nearestSquared = Double.MAX_VALUE;
        for (Flower flower : field.getFlowers().values()) {
            double distanceSquared = horizontalDistanceSquared(origin, flower.getBlock());
            if (distanceSquared < nearestSquared) {
                nearest = flower;
                nearestSquared = distanceSquared;
            }
        }
        return nearest;
    }

    private void fall(BeeSwarmPlayer simulatorPlayer, Flower target, Field field, GumdropDrop drop, long fallTicks) {
        Location start = getLandingLocation(target).add(0, drop.getFallHeight(), 0);
        CustomEffect effect = new CustomEffect.Builder()
                .texture(drop.getTextures().toArray(String[]::new))
                .color(
                        Palette.PURPLE,
                        Palette.PURPLE_LIGHT,
                        Palette.GREEN,
                        Palette.GREEN_LIGHT
                )
                .size(drop.getSize())
                .velocity(0, 0)
                .gravity(getGravity(drop.getFallHeight(), fallTicks))
                .rotationZ(0, 360)
                .lifeTicks((int) fallTicks + REST_TICKS)
                .lookAtPlayer(true)
                .physics(true)
                .build();
        Player player = simulatorPlayer.getPlayer();
        if (player != null) {
            Wada.get().getParticleManager().spawn(effect, start, 1, player);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> spawnBlob(simulatorPlayer, target, field,
                drop.getBlobRadius(), drop.getGooDuration(), WadaParticle.valueOf(drop.getSplashParticle())), fallTicks);
    }

    /**
     * @return the acceleration, in blocks/tick², that makes a particle at rest fall {@code height}
     * blocks in {@code ticks} ticks, as it gains speed before it moves on every tick
     */
    private static double getGravity(double height, long ticks) {
        return 2 * height / (ticks * (ticks + 1));
    }

    private void spawnBlob(BeeSwarmPlayer simulatorPlayer,
                           Flower center,
                           Field field,
                           double blobRadius,
                           Duration gooDuration,
                           WadaParticle splashParticle) {
        Player player = simulatorPlayer.getPlayer();
        if (player != null) {
            Wada.get().getParticleManager().spawn(splashParticle, getLandingLocation(center), player);
        }

        long removeTime = System.currentTimeMillis() + gooDuration.toMillis();
        for (Flower flower : getBlob(center, field, blobRadius)) {
            cover(flower, removeTime);
        }
    }

    /**
     * Covers the flower with goo for {@code gooDuration}, unless its goo already lasts longer.
     */
    public void cover(Flower flower, Duration gooDuration) {
        cover(flower, System.currentTimeMillis() + gooDuration.toMillis());
    }

    private void cover(Flower flower, long removeTime) {
        long currentRemoveTime = flower.getState(GooFlowerState.class)
                .map(FlowerState::getRemoveTime)
                .orElse(0L);
        if (currentRemoveTime < removeTime) {
            flowerService.applyState(flower, new GooFlowerState(removeTime));
        }
    }

    /**
     * @return the center flower and the flowers of the field in a random blob around it, no farther
     * than {@code radius} blocks from it
     */
    private Set<Flower> getBlob(Flower center, Field field, double radius) {
        List<double[]> discs = new ArrayList<>();
        discs.add(new double[]{0, 0, radius * CORE_RADIUS_SHARE});
        int lobes = random.nextInt(MIN_LOBES, MAX_LOBES + 1);
        for (int i = 0; i < lobes; i++) {
            double angle = random.nextDouble(2 * Math.PI);
            double distance = radius * random.nextDouble(MIN_LOBE_DISTANCE_SHARE, MAX_LOBE_DISTANCE_SHARE);
            double lobeRadius = radius * random.nextDouble(MIN_LOBE_RADIUS_SHARE, MAX_LOBE_RADIUS_SHARE);
            discs.add(new double[]{Math.cos(angle) * distance, Math.sin(angle) * distance, lobeRadius});
        }

        Block centerBlock = center.getBlock();
        int extent = (int) Math.ceil(radius);
        Set<Flower> blob = new LinkedHashSet<>();
        blob.add(center);
        for (int x = -extent; x <= extent; x++) {
            for (int z = -extent; z <= extent; z++) {
                if (!isInsideAny(discs, x, z)) continue;

                Flower flower = field.getFlowers().get(centerBlock.getRelative(x, 0, z).getBlockKey());
                if (flower != null) {
                    blob.add(flower);
                }
            }
        }
        return blob;
    }

    /**
     * @param discs each one an {@code {x, z, radius}} triple
     */
    private static boolean isInsideAny(List<double[]> discs, int x, int z) {
        for (double[] disc : discs) {
            if (Math.hypot(x - disc[0], z - disc[1]) <= disc[2]) {
                return true;
            }
        }
        return false;
    }

    private static Location getLandingLocation(Flower flower) {
        return flower.getBlock().getLocation().add(BLOCK_HALF_WIDTH, 0, BLOCK_HALF_WIDTH);
    }

    private static double horizontalDistanceSquared(Location origin, Block block) {
        double dx = block.getX() + BLOCK_HALF_WIDTH - origin.getX();
        double dz = block.getZ() + BLOCK_HALF_WIDTH - origin.getZ();
        return dx * dx + dz * dz;
    }

}
