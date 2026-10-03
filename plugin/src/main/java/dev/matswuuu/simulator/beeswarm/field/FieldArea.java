package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.ArrayList;
import java.util.List;

/**
 * The cylinder a field occupies: a world, a mid point, a radius and a height.
 *
 * <h2>Why this exists instead of {@code CylinderBB}</h2>
 *
 * <p>The monolith's {@code FieldService} expanded
 * {@code dev.matswuuu.sprukkit.util.boundingbox.CylinderBB}, and read each field's shape out of
 * the Wada world-objects registry with {@code gameWorldService.getUniqueBoundingBox(name)}. Neither
 * is on this platform: {@code sprukkit} is not a dependency, and the platform has no bounding-box
 * registry — its {@code SimulatorWorldService} exposes worlds, not shapes. So the three numbers
 * the monolith's cylinder carried are the configuration, and this record is where they live.
 *
 * <p>It is Bukkit-free so {@link #positions()} is plain arithmetic and can be tested. The monolith
 * built its blocks with {@code Block.getRelative}, which needs a live server and a loaded chunk.
 *
 * <p><b>{@code world} is a {@link dev.matswuuu.simulator.world.SimulatorWorld} id</b>, which is what
 * {@code configs/field.yml} declares ({@code world: 'apiary'}) and therefore what every
 * {@link FieldPosition} this record produces is keyed by. It is not a Bukkit world name; see
 * {@link FieldPosition} for the one convention and {@link WorldIds} for the translation.
 *
 * <h2>The distance test is three-dimensional, and that is the monolith's</h2>
 *
 * <p>{@code CylinderBB.getBlocks} kept a block when
 * {@code centerBlock.getLocation().distanceSquared(b.getLocation()) <= radius * radius} — the
 * squared distance includes the vertical component, so a field two blocks tall is not a disc of
 * {@code radius} extruded: the outer rings are eaten away by the height. Ported unchanged, because
 * it is what the monolith's field sizes mean.
 */
public record FieldArea(String world, V3 mid, double radius, double height) {

    /**
     * Every block the area covers, in a fixed order.
     *
     * <p>The monolith collected these into a {@code HashSet<Block>}, so its iteration order was
     * whatever identity hash codes produced. This returns a list ordered by the loops below
     * (x outer, then y, then z), which makes a field's colour and starting-value assignment
     * reproducible across runs instead of arbitrary. Nothing depended on the old order — the
     * colours came out of a random map either way — so ordering it is a gain, not a change.
     */
    public List<FieldPosition> positions() {
        int blockRadius = (int) radius;
        int blockHeight = (int) height;
        double squaredRadius = radius * radius;
        int centreX = (int) Math.floor(mid.getX());
        int centreY = (int) Math.floor(mid.getY());
        int centreZ = (int) Math.floor(mid.getZ());

        List<FieldPosition> positions = new ArrayList<>();
        for (int x = -blockRadius; x <= blockRadius; x++) {
            for (int y = -blockHeight; y <= blockHeight; y++) {
                for (int z = -blockRadius; z <= blockRadius; z++) {
                    double distanceSquared = (double) x * x + (double) y * y + (double) z * z;
                    if (distanceSquared <= squaredRadius) {
                        positions.add(new FieldPosition(world, centreX + x, centreY + y, centreZ + z));
                    }
                }
            }
        }
        return List.copyOf(positions);
    }

}
