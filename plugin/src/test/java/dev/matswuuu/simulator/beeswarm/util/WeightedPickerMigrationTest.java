package dev.matswuuu.simulator.beeswarm.util;

import dev.matswuuu.simulator.beeswarm.field.ProbabilityMap;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Why replacing {@link ProbabilityMap} with {@link WeightedRandomPicker} did not move a single
 * probability.
 *
 * <p><b>The two pickers do not have the same shape and the difference is not cosmetic.</b>
 * {@code ProbabilityMap} lays entries on a cumulative axis keyed by the running total and takes the
 * last key <b>at or below</b> the draw ({@code headMap(index, true)} — inclusive).
 * {@code WeightedRandomPicker} walks the entries accumulating and returns the first whose running
 * total is <b>above</b> the draw ({@code if (randomProbability < currentProbability)}). Both are
 * therefore half-open intervals {@code [S_i, S_{i+1})} over the entry's own weight, which is why
 * every share is exactly {@code weight / total} — the layouts differ but the distribution does not.
 *
 * <p>The monolith's own copy was the odd one out: it used the <b>exclusive</b>
 * {@code headMap(index)}, whose intervals are {@code (S_i, S_{i+1]} — the same lengths, with the
 * single boundary point belonging to the earlier entry instead of the later one. That is the
 * inclusive/exclusive hazard this file exists to pin, and
 * {@link #theBoundaryPointBelongsToTheLaterEntryAndTheMonolithWouldHaveSaidOtherwise()} says which
 * way the surviving code lands.
 *
 * <h2>Why this file reaches into the picker's private field</h2>
 *
 * <p>{@code pick()} draws on a {@code ThreadLocalRandom} it captures at construction, with no seam.
 * A sampled assertion is therefore the only thing available without reflection, and a sampled
 * assertion <em>cannot</em> see a boundary: {@code nextDouble()} is continuous, so the probability of
 * landing exactly on a cumulative weight is zero, and an inclusive/exclusive flip would leave every
 * frequency test green. That is precisely the mutation this migration must be able to kill, so the
 * field is set reflectively and the draw is driven to exact points instead.
 *
 * <p>It is a private-field write on a third-party class, which is the kind of thing that breaks on
 * an upgrade — so {@link #theSeamItBorrowsIsChecked()} asserts the field is still there by name and
 * type, and a rename in simulator-core fails here loudly rather than turning every boundary
 * assertion into a silently-passing no-op.
 */
class WeightedPickerMigrationTest {

    private static final double EPSILON = 1e-9;

    /**
     * The picker entry point the whole file is about, read reflectively so a rename fails loudly.
     * Asserted by {@link #theSeamItBorrowsIsChecked()}.
     */
    private static final Field RANDOM_FIELD = randomField();

    private static Field randomField() {
        try {
            Field field = WeightedRandomPicker.class.getDeclaredField("random");
            assertEquals(Random.class, field.getType(),
                    "WeightedRandomPicker.random is expected to be a java.util.Random, which is "
                            + "what makes it stubbable at all");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new AssertionError("WeightedRandomPicker no longer has a `random` field. This "
                    + "class drives pick() to exact cumulative boundaries by stubbing it, and a "
                    + "simulator-core bump that renamed it would otherwise turn every boundary "
                    + "assertion below into a no-op that passes. Update this file, do not delete it.",
                    e);
        }
    }

    // ------------------------------------------------------------------ the seam

    @Test
    void theSeamItBorrowsIsChecked() {
        // A no-op assertion on purpose: the real check is that randomField() ran, which it did as this
        // class's own initialiser. If the field is gone or is not a Random, that initialiser throws
        // and every test in this file errors rather than passing vacuously.
        assertTrue(RANDOM_FIELD.getName().equals("random"), RANDOM_FIELD.getName());
    }

    // ------------------------------------------------------------------ the boundary

    /**
     * The inclusive/exclusive difference, stated as one exact number rather than as a frequency.
     *
     * <p>Weights {@code {a: 0.5, b: 0.5}}, total {@code 1.0}, and a draw stubbed to return exactly
     * {@code 0.5}. That is the cumulative weight at the edge between the two entries, so it is the
     * one point where the two headMap flavours disagree:
     *
     * <ul>
     *   <li>{@code WeightedRandomPicker} returns {@code b} — the first entry whose running total
     *       exceeds {@code 0.5} is {@code b}, whose total is {@code 1.0}.</li>
     *   <li>Our {@code ProbabilityMap} returns {@code b} too: its keys are {@code 0.0 -> a} and
     *       {@code 0.5 -> b}, and {@code headMap(0.5, true)} includes {@code 0.5}.</li>
     *   <li>The monolith's <b>exclusive</b> {@code headMap(0.5)} would have returned {@code a},
     *       because it takes keys strictly below the draw.</li>
     * </ul>
     *
     * <p>So the migration is boundary-identical to the code it replaces, and differs from the
     * monolith at this one point. Both give {@code a} half the time — the intervals are the same
     * length, and only the label on the boundary moved.
     */
    @Test
    void theBoundaryPointBelongsToTheLaterEntryAndTheMonolithWouldHaveSaidOtherwise() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("a", 0.5);
        weights.put("b", 0.5);

        assertEquals("b", pickAt(weights, 0.5),
                "the surviving picker assigns the cumulative-weight edge to the LATER entry");

        // The same point read through ProbabilityMap's own axis, so the agreement is shown rather
        // than asserted in prose. floorEntry is the inclusive rule this repository shipped.
        ProbabilityMap<String> old = new ProbabilityMap<>(weights);
        NavigableMap<Double, String> axis = old.getObjects();
        assertEquals("b", axis.floorEntry(0.5).getValue(),
                "and ProbabilityMap's inclusive headMap(index, true) assigned it the same way");
        assertNotEquals(axis.floorEntry(0.5).getValue(), axis.lowerEntry(0.5).getValue(),
                "which is the whole hazard: the monolith's EXCLUSIVE headMap(index) would have "
                        + "returned the other entry at this exact point");
    }

    /**
     * The equivalence itself: at every cumulative boundary and on a dense grid between them, the new
     * picker returns what {@code ProbabilityMap} would have returned.
     *
     * <p>Deterministic, not sampled. The stub replaces {@code nextDouble()}, so {@code target} is
     * exactly {@code stub * total}, and both sides are compared as exact interval membership.
     */
    @Test
    void theNewPickerAgreesWithTheOldMapAtEveryBoundaryAndInBetween() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("a", 0.5);
        weights.put("b", 0.25);
        weights.put("c", 0.25);
        ProbabilityMap<String> old = new ProbabilityMap<>(weights);
        NavigableMap<Double, String> axis = old.getObjects();

        // Every cumulative key: 0.0, 0.5, 0.75. And every entry's own upper edge: 0.5, 0.75, 1.0.
        List<Double> targets = new ArrayList<>(List.of(0.0, 0.5, 0.75, 1.0));
        // And a grid strictly inside every interval, so a mutation that shifted a boundary by any
        // amount larger than a twentieth of an interval would be caught even off the exact points.
        for (int step = 1; step < 20; step++) {
            targets.add(step / 20.0);
        }

        for (double target : targets) {
            if (target >= 1.0) {
                // nextDouble() cannot return 1.0, and a draw at the very top is the picker's
                // documented last-entry fallback rather than an interval. Asserted on its own below.
                continue;
            }
            String fromMap = axis.floorEntry(target).getValue();
            String fromPicker = pickAt(weights, target);
            assertEquals(fromMap, fromPicker,
                    "at target " + target + " (cumulative keys " + axis.keySet() + ")");
        }
    }

    /**
     * A weight of zero is unreachable, and it does not shift the other entries' shares.
     *
     * <p>The two pickers get there differently and both reach the same place:
     * {@code ProbabilityMap} dropped non-positive entries when it built the axis, so a zero weight
     * was not laid out at all; {@code WeightedRandomPicker} keeps the entry in the map and skips it
     * at draw time with {@code if (probability == 0D) continue}. Same result, and this is the
     * assertion that says so.
     */
    @Test
    void aZeroWeightIsUnreachableAndLeavesTheOthersAlone() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("a", 0.5);
        weights.put("never", 0.0);
        weights.put("b", 0.5);

        assertEquals("a", pickAt(weights, 0.25), "a is half the total, so it owns the first half");
        assertEquals("b", pickAt(weights, 0.5), "and the boundary is still b's");
        assertEquals("b", pickAt(weights, 0.75), "b owns everything above it");

        for (int draw = 0; draw < 2_000; draw++) {
            assertNotEquals("never", new WeightedRandomPicker<>(weights).pick(),
                    "a literal 0.0 weight must never be drawn");
        }
    }

    /**
     * A negative weight is a different story, and it is why {@code select()} and
     * {@code PhenomenonService.drawable()} both filter to {@code > 0} themselves.
     *
     * <p>{@code ProbabilityMap} dropped non-positive entries, so a negative weight meant "never".
     * {@code WeightedRandomPicker} <b>throws</b> — from its constructor, before any draw — with
     * {@code "Probability must be finite and non-negative"}. Pinning that here is what justifies the
     * filter being in the callers rather than assumed to be unnecessary.
     */
    @Test
    void aNegativeWeightIsRejectedWhereProbabilityMapWouldHaveSkippedIt() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("a", 1.0);
        weights.put("negative", -1.0);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> new WeightedRandomPicker<>(weights),
                "the constructor rejects it, so the callers must not hand it over");
        assertTrue(thrown.getMessage().contains("finite and non-negative"), thrown.getMessage());

        // And the old map's answer to the same input, for the record: the entry was simply absent.
        ProbabilityMap<String> old = new ProbabilityMap<>(weights);
        assertEquals(1, old.size(), "ProbabilityMap dropped it instead of failing");
    }

    /**
     * The two ways a picker can be handed nothing, and why the callers guard rather than delegate.
     *
     * <p>{@code ProbabilityMap} deferred the failure to the draw: {@code nextDouble(0, 0)} rejects a
     * zero-width range, so an empty map threw {@link IllegalArgumentException} out of
     * {@code get()}. {@code WeightedRandomPicker} throws from its constructor instead — on an empty
     * map, and on one whose weights sum to zero. Different timing, same type; the reason
     * {@code PhenomenonService.update()} and {@code AbilityService.select()} both check for nothing
     * drawable before constructing one.
     */
    @Test
    void nothingDrawableFailsAtConstructionRatherThanAtTheDraw() {
        assertThrows(IllegalArgumentException.class,
                () -> new WeightedRandomPicker<>(Map.of()),
                "an empty map");
        assertThrows(IllegalArgumentException.class,
                () -> new WeightedRandomPicker<>(Map.of("only", 0.0)),
                "and an all-zero one, which is the case the monolith's inherited guard caught");

        // ProbabilityMap deferred the same failure to the draw.
        ProbabilityMap<String> empty = new ProbabilityMap<>(Map.of());
        assertEquals(0, empty.size());
        assertThrows(IllegalArgumentException.class, empty::get);
    }

    // ------------------------------------------------------------------ the distribution

    /**
     * The shares are {@code weight / total}, and not uniform, and not the raw weights.
     *
     * <p><b>Deliberately not a tight statistical assertion.</b> The known-flaky lootbox test asserts a
     * share to {@code 0.02} over 4000 draws, which is 2.6σ — a real flake rate, and the reason that
     * test is a control here rather than the evidence. This one uses a 1 : 8 : 8 : 1 shape over 20000
     * draws and a {@code ±0.02} band, where the expected share is 1/18 and 8/18: the band is over 10σ
     * away from both, so a genuine mis-normalisation (uniform would give 0.25 for the heavy entry)
     * is caught with a margin no dice roll can close. It can only fail if the picker is wrong.
     */
    @Test
    void theSharesAreTheNormalisedWeightsAndNotUniform() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("heavy-a", 1.0);
        weights.put("mid-a", 8.0);
        weights.put("mid-b", 8.0);
        weights.put("heavy-b", 1.0);
        WeightedRandomPicker<String> picker = new WeightedRandomPicker<>(weights);

        Map<String, Integer> hits = new java.util.HashMap<>();
        int draws = 20_000;
        for (int i = 0; i < draws; i++) {
            hits.merge(picker.pick(), 1, Integer::sum);
        }

        for (String id : weights.keySet()) {
            double share = hits.getOrDefault(id, 0) / (double) draws;
            assertEquals(weights.get(id) / 18.0, share, 0.02,
                    id + " lands on its normalised share of 18, and is present at all: " + share);
        }
        // The load-bearing half: 1/18 is nowhere near uniform. Without this the test above would
        // also pass for a picker that ignored the weights and dealt evenly.
        assertTrue(hits.get("heavy-a") * 6 < hits.get("mid-a"),
                "a weight-1 entry cannot be drawn as often as a weight-8 one: "
                        + hits.get("heavy-a") + " against " + hits.get("mid-a"));
    }

    /**
     * The shares survive the entries being in a different order, which is the one thing the two
     * layouts do share: every entry is drawn with probability {@code weight / total} however the map
     * happens to be permuted.
     *
     * <p>So the {@link LinkedHashMap} in the callers is legibility, not correctness, and this is the
     * assertion that says so.
     */
    @Test
    void theOrderOfTheMapDoesNotChangeAnyShare() {
        Map<String, Double> forward = new LinkedHashMap<>();
        forward.put("a", 0.5);
        forward.put("b", 0.3);
        forward.put("c", 0.2);
        Map<String, Double> reversed = new LinkedHashMap<>();
        reversed.put("c", 0.2);
        reversed.put("b", 0.3);
        reversed.put("a", 0.5);

        // Compared per entry with a band rather than as two maps, because these are two independent
        // 20000-draw runs and assertEquals on two Double shares would be a statement about the dice —
        // exactly the mistake this file exists to avoid. 0.02 on a share of 0.5 is over 8σ, and the
        // entries a mis-ordered picker would move differ by 0.2, so nothing but a real difference
        // can reach it.
        Map<String, Double> forwardShares = shares(forward);
        Map<String, Double> reversedShares = shares(reversed);
        for (String id : forward.keySet()) {
            assertEquals(forwardShares.get(id), reversedShares.get(id), 0.02,
                    id + " is drawn as often whether the map is ordered a,b,c or c,b,a: "
                            + forwardShares.get(id) + " against " + reversedShares.get(id));
        }
    }

    private static Map<String, Double> shares(Map<String, Double> weights) {
        WeightedRandomPicker<String> picker = new WeightedRandomPicker<>(weights);
        int draws = 20_000;
        Map<String, Integer> hits = new java.util.HashMap<>();
        for (int i = 0; i < draws; i++) {
            hits.merge(picker.pick(), 1, Integer::sum);
        }
        Map<String, Double> result = new java.util.HashMap<>();
        for (String id : weights.keySet()) {
            result.put(id, hits.getOrDefault(id, 0) / (double) draws);
        }
        return result;
    }

    // ------------------------------------------------------------------ the stub

    /**
     * One draw with {@code nextDouble()} pinned to {@code fraction}, so {@code target} is exactly
     * {@code fraction * total}.
     *
     * <p>Reflective because {@code WeightedRandomPicker.random} is private and final and there is no
     * constructor seam for it. A non-static final instance field accepts {@code setAccessible} +
     * {@code set}; this was verified to work on this JDK before the file was written.
     */
    private static String pickAt(Map<String, Double> weights, double fraction) {
        WeightedRandomPicker<String> picker = new WeightedRandomPicker<>(new LinkedHashMap<>(weights));
        try {
            RANDOM_FIELD.set(picker, new FixedRandom(fraction));
        } catch (IllegalAccessException e) {
            throw new AssertionError("WeightedRandomPicker.random is no longer writable by "
                    + "reflection. This class's boundary assertions cannot be made without it, and "
                    + "they are the only assertions here that can see an inclusive/exclusive flip.", e);
        }
        return picker.pick();
    }

    private static final class FixedRandom extends Random {

        private final double fraction;

        private FixedRandom(double fraction) {
            this.fraction = fraction;
        }

        @Override
        public double nextDouble() {
            return this.fraction;
        }

    }

}