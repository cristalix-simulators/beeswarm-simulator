package dev.matswuuu.simulator.beeswarm.util;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;

import java.util.ArrayList;
import java.util.List;

/**
 * The block set a flame or a bubble collects from, and the reason {@code patches-collect} is a
 * count rather than a radius. The monolith's
 * {@code dev.matswuuu.beeswarm.utils.PatchUtil}.
 *
 * <h2>The three steps, verbatim</h2>
 *
 * <pre>{@code
 *   diameter = sqrt(patches)
 *   radius   = ((int) diameter - 1) / 2
 *   blocks   = BlockUtils.getVolume(mid, radius)
 *   if (diameter - floor(diameter) > 0) {           // a non-square count
 *       radius += 1
 *       blocks += the four axis neighbours at +/- radius
 *   }
 * }</pre>
 *
 * <p>So {@code patches-collect: 9} is a perfect square and yields a radius-1 disc of five blocks
 * plus nothing; {@code 29} is not and yields a radius-2 disc of thirteen blocks plus four more at
 * distance three. Those are the two shipped values — the flame's and the bubble's — and they are
 * why the two subsystems reach different distances from the same config key.
 *
 * <h2>{@code BlockUtils.getVolume} is not on this classpath, and what stands in for it</h2>
 *
 * <p>{@code BlockUtils} lives in the {@code sprukkit} library and is in neither this repository nor
 * {@code simulator-core}, so its inclusion test cannot be read from the tree this port is written
 * against. {@code SprinklerService.spray} had the same question — the monolith's sprinkler also
 * walked {@code BlockUtils.getVolume(mid, radius)} — and its class javadoc records the reasoning
 * this reuses: every caller hands the result straight to a flower lookup keyed on block
 * coordinates, so sub-block precision of the centre cannot matter, and the sibling
 * {@code getCylVolume} in the same library tests {@code dx^2 + dz^2 <= radius^2} over
 * <em>integer</em> offsets. With a sprinkler there is no vertical component; with a flame or a
 * bubble there is none here either, because a field's flowers are all at one height
 * ({@code FieldArea} expands one {@code y}) and both subsystems' own radius is horizontal.
 *
 * <p><b>So the shape is a flat disc, and this class says so once for both callers</b> rather than
 * each of them re-deriving it. The disc is at the centre's own {@code y}.
 *
 * <h2>No {@code Block}, no {@code Location}, no Bukkit</h2>
 *
 * <p>The monolith took a {@code Block} and called {@code mid.getRelative(...).getLocation()}. Here
 * the centre is a {@link FieldPosition} — world name and block coordinates — and the caller turns
 * the positions it gets back into flowers through
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getFlowerBlock(FieldPosition)}, which
 * needs no Bukkit type at all. That is the same narrowing slice 36 made for a sprinkler placement:
 * the value is derived from a block position, never translated into a Bukkit {@code Location}.
 *
 * <h2>{@code patches <= 0} still returns the centre block, and that is the monolith's</h2>
 *
 * <p>{@code sqrt(0)} is {@code 0.0}, {@code ((int) 0.0 - 1) / 2} is {@code 0} in Java's truncating
 * integer division, and a radius-0 volume is the single centre block. So {@code patches-collect:
 * 0} means "this flame collects from the flower it was spawned on" and not "from nowhere". A
 * negative count gives {@code NaN}, which casts to {@code 0} and compares false, so it lands on the
 * same answer. Both configurations are refused by
 * {@link dev.matswuuu.simulator.beeswarm.flame.FlameConfiguration}'s own bounds; the behaviour is
 * named so that it is a fact rather than an accident nobody checked.
 */
public final class PatchUtil {

    private PatchUtil() {
    }

    /**
     * The blocks {@code patches} covers around {@code centre}, in the order the monolith's list
     * produced them: the disc row by row, then the four extra axis neighbours when the count was
     * not a perfect square.
     *
     * @param patches the config's {@code patches-collect}; a count, not a radius — see the class
     *                comment for why
     * @param centre  the block the flame or bubble sits on
     * @return a fresh, modifiable list; never {@code null}
     */
    public static List<FieldPosition> surroundingPatches(int patches, FieldPosition centre) {
        double diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;
        List<FieldPosition> blocks = disc(centre, radius);
        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;
            blocks.add(offset(centre, radius, 0));
            blocks.add(offset(centre, -radius, 0));
            blocks.add(offset(centre, 0, radius));
            blocks.add(offset(centre, 0, -radius));
        }
        return blocks;
    }

    /**
     * The flat disc {@code dx^2 + dz^2 <= radius^2}, at {@code centre}'s own {@code y}.
     *
     * <p>A radius of zero is the centre alone and a negative radius is nothing — the loop bounds
     * simply do not execute, which is the monolith's behaviour for a radius a caller could not have
     * asked for and which the two configs' own bounds rule out.
     */
    private static List<FieldPosition> disc(FieldPosition centre, int radius) {
        List<FieldPosition> blocks = new ArrayList<>();
        if (radius < 0) {
            return blocks;
        }
        if (radius == 0) {
            blocks.add(centre);
            return blocks;
        }
        double squared = (double) radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if ((double) dx * dx + (double) dz * dz > squared) {
                    continue;
                }
                blocks.add(offset(centre, dx, dz));
            }
        }
        return blocks;
    }

    /** A horizontal offset in the same world, at the same height. */
    public static FieldPosition offset(FieldPosition centre, int dx, int dz) {
        return new FieldPosition(centre.world(), centre.x() + dx, centre.y(), centre.z() + dz);
    }
}
