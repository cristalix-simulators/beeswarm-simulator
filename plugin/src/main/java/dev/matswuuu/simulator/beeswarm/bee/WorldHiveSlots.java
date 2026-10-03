package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.BaseWorld;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The hive slots, read once from the <b>starting</b> world's map {@code hiveslot} points. The
 * monolith's {@code dev.matswuuu.beeswarm.hive.slot.HiveSlotService}, minus everything that is not
 * the lookup.
 *
 * <h2>Only the lookup is here, and that is the seam's own contract</h2>
 *
 * <p>{@link HiveSlotSource} says the wave that ports {@code HiveSlotService} replaces this. So
 * this is the coordinate half and nothing else:
 *
 * <ul>
 *   <li><b>No barrier blocks.</b> The monolith set each slot's block to {@code Material.BARRIER}
 *       and cancelled breaking it. Both are world mutations taken at construction, and neither is
 *       observable while nothing is converting.</li>
 *   <li><b>No item frames.</b> Those are the render half, and the client half is not ported.</li>
 *   <li><b>No yaw from the point's tag.</b> The monolith did
 *       {@code Float.parseFloat(point.getTag()) + 180}, which throws on a null or non-numeric
 *       tag. A {@link V3} has no yaw, so there is nothing to put it in — and dropping the parse
 *       also drops a crash that would have taken boot down over a map annotation.</li>
 *   <li><b>No {@code HIVE_SLOTS_LOAD} push and no per-slot refresh.</b> The monolith's
 *       {@code onGamePlayerInitialize} flattened all three coordinates of every slot into one
 *       {@code double[]} and pushed it on {@code bss:slots-load}, and {@code onPlayerChangeWorld}
 *       re-sent an item frame per bee. Those are the render half again, and the client that reads
 *       them is not ported.</li>
 * </ul>
 *
 * <h2>Sorted by height, because the bee index IS the slot index</h2>
 *
 * <p>The monolith sorted the list and then indexed it, so bee {@code i} occupies the {@code i}-th
 * slot from the bottom. Ties keep the map's own order: {@code BaseWorld.getPoints(String)} is
 * {@code List.copyOf(points.get(name))} — verified in the resolved {@code dev.matswuuu.world:world}
 * jar — and {@code List.copyOf} preserves encounter order, so a tie-break is the map's declaration
 * order and not the sort's.
 *
 * <h2>What the order decides, exactly — an earlier draft called it "load-bearing"</h2>
 *
 * <p>This comment used to say the order was "load-bearing rather than cosmetic", and
 * {@code BeeSwarmWiringTest} repeated the word in the assertion that pins the sort. A claim
 * repeated in two files and never checked is exactly what makes it suspect, so here is what is
 * actually true — and the answer turns out to be smaller than either version claimed.
 *
 * <p><b>The index is persisted; the coordinates are not.</b> {@code beeIndex} is the index into
 * {@code BeeSwarmPlayer.getBees()}, which {@code BeeSwarmPlayerDocument} writes and reads as an
 * ordered list, and {@code ServerBeeEntityController.tick} hands that same index to every handler.
 * So a given bee keeps its index across sessions, while its coordinates are re-derived here at
 * every boot from map data nobody in this repository controls. <b>The sort is what makes that
 * derivation reproducible</b> — without it, slot {@code i} is whatever order {@code getPoints()}
 * happened to return, and nothing in this repository or the platform's contract says that is the
 * same order on the next boot.
 *
 * <p><b>And that is all it decides: where a bee sits, never what it pays.</b> The spin's per-bee
 * state is keyed on {@code beeIndex}
 * ({@code convertingBeeMap.get(playerId).computeIfAbsent(beeIndex, ...)}), {@code makeHoney} takes
 * the same index, and {@code BeeEntityController.isTargetReached} is a squared distance between two
 * {@link V3}s — and a {@link V3} has no world in it, so the bee converges on whatever coordinates
 * it was handed. Permute this list and every converting bee moves to a different physical slot at
 * the next boot; the player's honey is unchanged.
 *
 * <p><b>The length does not change the income either, which is the half that is not obvious.</b>
 * {@link #position(int)} throws {@link IndexOutOfBoundsException} for an index past the end — pinned
 * for the empty case by
 * {@code BeeSwarmWiringTest.aMapWithNoHiveslotPointIsEmptyRatherThanFatal} — and the throw escapes
 * {@code BeeHiveHandler.handle} and {@code BeeEntityController.move} into the per-bee
 * {@code catch (RuntimeException)} in {@code ServerBeeEntityController.tick}. The natural reading is
 * that the bee stops earning. It does not: because the failed call never reaches the
 * {@code bee.setTarget} in {@code move}, the bee's target is still the player's own position, its
 * position is still there too, {@code isTargetReached} stays true and the spin advances on schedule.
 * {@code BeeHiveHandlerTest.aBeeWhoseSlotLookupThrowsStillPaysAtTheSameCadence} runs it and gets the
 * same 53rd call the happy path gets. So a roster larger than the map's {@code hiveslot} count costs
 * a bee that spins in place at the player instead of at the hive, and one error line per bee per
 * tick — not a player earning less.
 *
 * <p>So: a reproducible order, and a length whose failure mode is a log flood and a bee in the wrong
 * place. Anyone reading "load-bearing" here and concluding that changing the sort would change
 * somebody's income has read more into it than the code supports.
 *
 * <h2>The STARTING world and no other — which is what settles the bare-{@link V3} hazard</h2>
 *
 * <p>This section used to be headed "All worlds, not the start world — a deliberate divergence", and
 * it described a real defect in its own words: a second world declaring {@code hiveslot} would put
 * its slots into the same index space, so bee {@code i} would orbit coordinates meaningful in a
 * world it is not in, and <b>nothing detects that</b>, because {@link HiveSlotSource} returns a bare
 * {@link V3} and cannot say which world a slot belongs to. It accepted the divergence because the
 * starting world was not knowable: there was no world config, so reading "every world" was the only
 * option that was not a guess.
 *
 * <p><b>There is a world config now</b> — {@code configs/world.yml}, with
 * {@code simulator.world.startingWorldId: 'apiary'} — and the platform exposes the answer directly
 * as {@code SimulatorWorldService.getStartingWorld()}. So this reads the monolith's world and the
 * guess is gone.
 *
 * <p><b>That makes a multi-world {@code hiveslot} structurally impossible rather than merely
 * undetected.</b> One world contributes, so there is no second world's coordinates to be handed to
 * a bee standing in the first, and the hazard cannot be reached by adding a world to the config —
 * which is the only way it could ever have been reached. This is the fix the old section pointed at
 * ("filter to the player's world here, not to widen anything downstream"), arrived at from the other
 * end: rather than teaching {@link HiveSlotSource} about worlds, there is now only one world in its
 * index space and it needs to know nothing.
 *
 * <p><b>Behaviour is unchanged today, and that is the point.</b> The config ships exactly one world
 * and it <em>is</em> the starting world, so the sorted list is byte-for-byte the list this class
 * produced before. Nothing that already depended on the order moved. What changed is that the
 * divergence note is no longer true, and a comment outliving its code is this repository's most
 * reliable defect class — so it was rewritten rather than left to mislead the next reader into
 * thinking a cross-world slot was normal.
 *
 * <p>To keep the order total rather than platform-dependent, the map's points are taken in
 * declaration order before the y-sort, so the sequence is reproducible on any server.
 *
 * <h2>A map with no {@code hiveslot} point is empty, not a boot failure</h2>
 *
 * <p>The Wave 1 world config ships one world, {@code apiary}, and whether its map declares the
 * point is not something this repository can know — the map lives on the map service. <b>The read
 * itself cannot throw for a missing point</b>: {@code BaseWorld.getPoints(String)} is
 * {@code copyList(points.get(name))} where {@code copyList} folds a {@code null} to
 * {@code List.of()} — verified in the resolved {@code dev.matswuuu.world:world} jar. So an absent
 * point arrives here as an empty list, and the only thing this class owes it is the log line.
 *
 * <p><b>An unresolvable starting world is the same case, not a boot failure.</b>
 * {@code getStartingWorld()} throws {@code IllegalStateException("Starting world is missing")} when
 * {@code startingWorldId} names nothing — verified in the resolved platform jar — and this runs
 * inside {@code registerBeans()}. The platform treats a dangling {@code startingWorldId} as fatal at
 * load time, so in practice it cannot happen; but a map service that has not finished pasting a
 * world can, and one world short of pasted is not a reason to take every bee handler down. So the
 * throw is caught, warned about with the exception attached, and the result is the same empty list
 * an absent point produces.
 *
 * <p>The consequence is that {@link #position(int)} throws {@link IndexOutOfBoundsException} for
 * every index, which is the contract {@link HiveSlotSource} already documents. It is unreachable
 * while no handler is set converting, and it is the failure mode the interface chose over
 * inventing a coordinate: a wrong position would spin a bee around (0, 0, 0) and quietly pay out
 * honey for it.
 */
@Slf4j
public class WorldHiveSlots implements HiveSlotSource {

    /** The point name the map declares hive slots under. The monolith's literal. */
    public static final String POINT_NAME = "hiveslot";

    private final List<V3> slots;

    public WorldHiveSlots(SimulatorWorldService worldService) {
        this(read(worldService));
    }

    /**
     * Test seam: build the source over points already extracted from the world.
     *
     * <p>Same shape as {@code FieldService}'s test-seam constructor, and for the same reason: the
     * classes behind the real one — {@code WorldPoint}, {@code BaseWorld} — need
     * {@code ru.cristalix.core:bukkit-api}, which this module's test classpath must not carry.
     * {@code FieldService} splits its expansion the same way, so the two read alike.
     *
     * <p>What this does <b>not</b> cover is the world read itself: that the {@code hiveslot} point
     * name is the right one, that it is read off the <em>starting</em> world, and that a world with
     * no pasted map is survived. Those are compile-checked against the resolved jars and unverified
     * at runtime — see the task report.
     */
    public WorldHiveSlots(List<V3> points) {
        this.slots = sorted(points);
    }

    /**
     * The monolith's read: {@code gameWorldService.getPoints(gameWorldService.getGameWorld(START),
     * "hiveslot")}, on one world.
     *
     * <p>Reads {@code getLocation()} rather than {@code getAdjustedLocation()} because the adjusted
     * form parses the point's tag and <b>throws</b> {@code MalformedTagException} on a non-numeric
     * one — a map annotation must not be able to take boot down. {@link
     * dev.matswuuu.simulator.beeswarm.hive.HiveZone} reads it the same way and says why.
     *
     * <p>Points are taken in declaration order and the y-sort below then makes the result total, so
     * two slots at one height keep a defined position rather than whatever order the platform's map
     * happened to hand back.
     */
    private static List<V3> read(SimulatorWorldService worldService) {
        SimulatorWorld start;
        try {
            start = worldService.getStartingWorld();
        } catch (RuntimeException e) {
            // `getStartingWorld()` is `getWorld(startingWorldId).orElseThrow(...)` - verified in the
            // resolved jar, where the supplier news an IllegalStateException("Starting world is
            // missing"). Caught rather than propagated because this runs inside registerBeans(), and
            // the class's contract is that a world the platform cannot name degrades to no slots
            // rather than taking every bee handler with it.
            log.warn("The starting world could not be resolved, so the hive has no slots and a "
                    + "converting player would throw. Check simulator.world.startingWorldId.", e);
            return List.of();
        }

        // A loaded world whose map has not finished pasting answers null here; the platform's own
        // world weather sweep skips the same case rather than failing, for the same reason.
        BaseWorld map = start.getMap();
        if (map == null) {
            log.warn("The starting world '{}' has no pasted map, so the hive has no slots and a "
                    + "converting player would throw.", start.getId());
            return List.of();
        }

        List<V3> points = map.getPoints(POINT_NAME).stream()
                .map(point -> point.getLocation())
                .map(location -> new V3(location.getX(), location.getY(), location.getZ()))
                .toList();

        if (points.isEmpty()) {
            // The world id is named because "no slots" is a map problem and the fix is in the map,
            // not in this log line. The world's id is the only thing here that could point at it.
            log.warn("World '{}' declares no '{}' point, so the hive has no slots and a converting "
                            + "player would throw.", start.getId(), POINT_NAME);
        }

        return points;
    }

    /**
     * Bottom to top, because the bee index is the slot index.
     *
     * <p>A stable sort on y alone, over a deterministically-ordered input — one world, its points in
     * declaration order. That makes the result a total order, so two slots at the same height keep a
     * defined position instead of whatever the platform happened to return.
     *
     * <p>The class comment says precisely what this ordering is and is not worth; the short version
     * is that it buys a reproducible index-to-coordinate mapping and no income change at all.
     */
    private static List<V3> sorted(List<V3> points) {
        List<V3> slots = new ArrayList<>(points);
        slots.sort(Comparator.comparingDouble(V3::getY));
        return List.copyOf(slots);
    }

    /**
     * A fresh {@link V3} per call.
     *
     * <p>{@link HiveSlotSource} requires this: the value goes straight into {@code bee.setTarget},
     * which stores it, so a shared instance would be aliased by every converting bee and one bee's
     * target would overwrite another's.
     */
    @Override
    public V3 position(int beeIndex) {
        return this.slots.get(beeIndex).copy();
    }

    /** How many slots the map declared. Zero is the documented no-point case, not an error. */
    public int size() {
        return this.slots.size();
    }

}
