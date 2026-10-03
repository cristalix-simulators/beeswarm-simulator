package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.util.V3;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Where a structure's NPC stands: a world id and three coordinates, resolved once at boot from the
 * map's own point annotations.
 *
 * <h2>The world id here is the same one everything else uses</h2>
 *
 * <p>Slice 35 recorded that {@code BssToken.worldId} is {@link dev.matswuuu.simulator.world.SimulatorWorld#getId}
 * while {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition}'s {@code world} was
 * {@code World.getName()}, both are {@code String}, and nothing throws when they disagree. The
 * sprinkler slice narrowed around it rather than through it. <b>That disagreement is gone</b>:
 * {@code FieldPosition.world} is a {@code SimulatorWorld} id now, so this class was already on the
 * right convention and needed no change to be correct — only to stop describing itself as a third
 * thing.
 *
 * <p><b>What is still true is that the structure family never takes a side, because it has
 * none.</b> The monolith's
 * structure configs never declared a world: they declared {@code location: "booster-red"}, a map
 * <em>point name</em>, and {@code LocationDeserializer} resolved it with
 * {@code GameWorldService.getUniquePointLocation}, which walks every game world and returns the
 * first {@code getLocation(worldWorld, point)}. The world came out of <em>whichever world declared
 * the point</em> — not out of a configuration the player or a field chose — and
 * {@code Structure.getLocation()} had exactly one reader in the whole monolith, the NPC's placement.
 *
 * <p>So this record carries {@link StructurePlacement#worldId()} as a
 * {@link dev.matswuuu.simulator.world.SimulatorWorld} id <b>for diagnostics only</b>: it names which
 * world declared the point, which is the only interesting question when one of ten points goes
 * missing. No rule reads it, nothing compares it to a {@code FieldPosition} or to a token's world
 * id, and no structure's behaviour can differ between the two conventions because there is no
 * comparison to differ in. {@link StructureNpcPlacer} then hands the coordinates to Wada as a Bukkit
 * {@link Location} and the world identity stops existing as a value at all.
 *
 * <h2>The resolution walks worlds in id order and first match wins, and that is
 * {@code HiveZone}'s contract</h2>
 *
 * <p>The platform's own {@code SimulatorWorldService.requireLocation(String)} is the direct
 * descendant of {@code getUniquePointLocation} — same loop, same first-match-wins, same "one point
 * name across all worlds" question — and it <b>throws</b> {@code IllegalStateException} when no world
 * declares the name. That throw would happen inside {@code registerBeans()}, before
 * {@code postInit()} has started the bee tick and before any player can log in, so a map missing one
 * of ten NPC points would take the plugin down over a map annotation.
 *
 * <p>So an absent point is <b>absent</b>, one warning names the scanned world ids and the structure ids that failed, and that NPC is left unplaced while the other eight still appear. Same choice,
 * same reason, and the same consequence {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots}
 * already accepted for {@code hiveslot}. A duplicate point is <b>not</b> a boot failure either: the
 * platform throws {@code IllegalStateException("Duplicate point ...")} and the first world in id
 * order wins here. With the Wave 1 config shipping one world the case is unreachable today.
 *
 * <h2>The lookup is a seam, and that is what makes the walk testable</h2>
 *
 * <p>{@link #resolve(Collection, List, PointLookup)} takes the world ids already sorted and a
 * {@link PointLookup}, so the ordering, the first-match rule and the absent case are unit-testable
 * without a Bukkit world. {@code dev.matswuuu.world.BaseWorld} cannot be mocked here — it needs
 * {@code ru.cristalix.core:bukkit-api}, which this module's test classpath must not carry, and a
 * Mockito mock of it fails with {@code NoClassDefFoundError: ru/cristalix/core/build/BuildWorldState}.
 * That is why {@code HiveZone} had to leave its own read untested; here the read is four lines
 * behind the seam and the seam's behaviours are covered.
 */
@Slf4j
public final class StructurePlacements {

    /**
     * The block-centre offset the monolith applied to x and z:
     * {@code structure.getLocation().clone().add(0.5, 0, 0.5)}.
     *
     * <p>The point names a <em>block</em> and the NPC stood on its middle, so x and z each gain half
     * a block. <b>y gains nothing</b> — the monolith's vector was {@code (0.5, 0, 0.5)}, and adding
     * {@link #CENTRE_OFFSET} to y as well would float every NPC half a block above the block its
     * point names, which is the kind of thing nobody notices until a screenshot does.
     */
    public static final double CENTRE_OFFSET = 0.5;

    private final Map<String, StructurePlacement> byStructureId;

    private StructurePlacements(Map<String, StructurePlacement> byStructureId) {
        this.byStructureId = byStructureId;
    }

    /**
     * Where {@code structure} stands, or {@code null} when no world declares its point.
     *
     * <p>A null structure is {@code null} rather than a throw, because the caller is walking a
     * configuration that was validated at boot.
     */
    public StructurePlacement get(Structure structure) {
        return structure == null ? null : this.byStructureId.get(structure.getId());
    }

    /** How many of the structures resolved. The boot log's headline number. */
    public int resolvedCount() {
        return this.byStructureId.size();
    }

    /**
     * Resolves every structure, scanning {@code worldIdsInOrder} and taking the first world that
     * declares each point.
     *
     * @param structures every structure in the registry
     * @param worldIdsInOrder the world ids, already sorted — the caller sorts them with
     *                        {@code SimulatorWorld::getId} so the answer does not depend on the
     *                        platform's iteration order
     * @param lookup the one call that needs a map, and the seam
     * @return the resolved placements, keyed by structure id and in declaration order; a structure
     *         whose point no world declares is simply absent
     */
    public static StructurePlacements resolve(Collection<Structure> structures,
                                             List<String> worldIdsInOrder,
                                             PointLookup lookup) {
        Objects.requireNonNull(structures, "structures");
        Objects.requireNonNull(worldIdsInOrder, "worldIdsInOrder");
        Objects.requireNonNull(lookup, "lookup");
        Map<String, StructurePlacement> resolved = new LinkedHashMap<>();
        List<String> absent = new ArrayList<>();
        for (Structure structure : structures) {
            StructurePlacement placement = null;
            for (String worldId : worldIdsInOrder) {
                placement = lookup.at(worldId, structure.getPoint());
                if (placement != null) {
                    break;
                }
            }
            if (placement == null) {
                absent.add(structure.getId());
                continue;
            }
            resolved.put(structure.getId(), placement);
        }
        if (!absent.isEmpty()) {
            log.warn("No world declares a map point for {} of {} structures, so those NPCs will not "
                            + "appear. Absent: {}. Scanned worlds: {}",
                    absent.size(), structures.size(), absent, worldIdsInOrder);
        }
        return new StructurePlacements(Collections.unmodifiableMap(resolved));
    }

    /**
     * The one static that reads a Bukkit {@link Location}, so the coordinate extraction is testable
     * even though {@code WorldPoint} is not.
     *
     * <p>{@code dev.matswuuu.world.WorldPoint} cannot be mocked on this module's test classpath — it
     * needs {@code ru.cristalix.core:bukkit-api} and a Mockito mock of it fails with
     * {@code NoClassDefFoundError}. A Bukkit {@link Location} can be, so the composition root's
     * lambda ends by handing the point's location here and the three coordinate reads live in a
     * method a test can drive. What remains untestable in the lambda is two {@code Optional.isEmpty}
     * checks and a {@code getPoint} call, which is as small as the seam allows.
     *
     * @return the placement, or {@code null} for a null location — a point whose location could not
     *         be read is treated as a point that world does not declare, so the walk moves on
     */
    public static StructurePlacement ofLocation(String worldId, Location location) {
        if (location == null) {
            return null;
        }
        return new StructurePlacement(worldId, location.getX(), location.getY(), location.getZ());
    }

    /** World ids in the order {@link #resolve} wants them: the platform's ids, sorted. */
    public static List<String> sorted(Collection<dev.matswuuu.simulator.world.SimulatorWorld> worlds) {
        return worlds.stream()
                .map(dev.matswuuu.simulator.world.SimulatorWorld::getId)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    /**
     * One structure's resolved position.
     *
     * <p>A record of a world id and three doubles, and <b>not</b> a Bukkit {@link Location}: the
     * only thing that needs one is {@link StructureNpcPlacer}, and a {@code Location} in the middle
     * of the boot path would make this class untestable and would put a world identity into a value
     * the rules never read.
     *
     * <p>{@link #location(World)} is the single translation to Bukkit, and it is the last place a
     * world is a value rather than a reference.
     */
    public record StructurePlacement(String worldId, double x, double y, double z) {

        /**
         * The Bukkit {@link Location} this placement is, in {@code world}, with the x and z
         * {@link StructurePlacements#CENTRE_OFFSET} applied and y untouched.
         *
         * <p>The world's <em>identity</em> is deliberately not re-checked against
         * {@link #worldId()}: the caller resolved the point from that world, so the id is a
         * diagnostic label here. Both are the same {@link
         * dev.matswuuu.simulator.world.SimulatorWorld} id, so there is no second convention left to
         * keep in step — the check would just be a second reading of a fact this record already
         * holds. See the class comment.
         */
        public Location location(World world) {
            if (world == null) {
                return null;
            }
            return new Location(world,
                    this.x + StructurePlacements.CENTRE_OFFSET,
                    this.y,
                    this.z + StructurePlacements.CENTRE_OFFSET);
        }

        /** The point's coordinates as a {@link V3}, for anything that wants this repository's type. */
        public V3 position() {
            return new V3(this.x, this.y, this.z);
        }
    }

    /**
     * "Does <em>this</em> world declare that point, and where is it?"
     *
     * <p>The one seam into {@code dev.matswuuu.world.BaseWorld}, which cannot be mocked on this
     * module's test classpath. Production returns the coordinates it read; a test returns whatever
     * the test declared.
     *
     * <p><b>One world per call, not the whole ordered list.</b> An earlier version took
     * {@code (List<String> worldIds, String point)} and looped internally, which pushed the
     * iteration order into the composition root's lambda — four untestable lines — and the order is
     * the one thing that has to be right when two worlds declare the same point. Mutation M12
     * reversed the list inside that lambda and <b>survived</b>: {@link StructurePlacementsTest} drives
     * {@link #resolve} with a fake lookup that already honours the order it is handed, so it could
     * not see a reversal happening upstream. The loop is here now, so the order is asserted here and
     * the untestable part is one {@code getPoint} call.
     */
    @FunctionalInterface
    public interface PointLookup {

        /**
         * @param worldId one world id, as the caller wants it tried
         * @param point the map point name from the structure's config entry
         * @return where the point is in that world, or {@code null} when that world does not declare
         *         it or has no such world at all
         */
        StructurePlacement at(String worldId, String point);
    }
}