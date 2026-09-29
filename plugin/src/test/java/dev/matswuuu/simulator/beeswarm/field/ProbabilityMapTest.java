package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The weighted picker, which decides each flower's colour and growth stage.
 *
 * <p>Nothing here asserts a distribution. A draw is random, so a frequency assertion would be flaky,
 * and this task is about a prefix-sum layout that either indexes correctly or does not. The
 * properties that are deterministic — the cumulative keys, the total, which entries are reachable
 * at all — are the ones worth pinning.
 */
class ProbabilityMapTest {

    @Test
    void theKeysAreTheCumulativeWeights() {
        // A LinkedHashMap, not Map.of: Map.of's iteration order is unspecified and salted per JVM
        // run, so the cumulative keys below would not be reproducible.
        Map<PollenColor, Double> weights = new LinkedHashMap<>();
        weights.put(PollenColor.WHITE, 68.0);
        weights.put(PollenColor.RED, 17.0);
        weights.put(PollenColor.BLUE, 15.0);
        ProbabilityMap<PollenColor> map = new ProbabilityMap<>(weights);

        // A prefix-sum layout: the key is the running total, which is why the map cannot be keyed by
        // its entries. The colours land in map iteration order, so only the keys are asserted.
        assertEquals(List.of(0.0, 68.0, 85.0), List.copyOf(map.getObjects().keySet()));
        assertEquals(100.0, map.getSum(), 1e-9);
        assertEquals(3, map.size());
    }

    @Test
    void aZeroWeightIsNeverReachable() {
        ProbabilityMap<PollenColor> map = new ProbabilityMap<>(
                Map.of(PollenColor.WHITE, 0.0, PollenColor.RED, 40.0, PollenColor.BLUE, 60.0));

        assertEquals(2, map.size(), "the zero-weight entry is not laid out at all");
        for (int draw = 0; draw < 500; draw++) {
            assertTrue(map.get() != PollenColor.WHITE, "a colour with weight 0 must never be drawn");
        }
    }

    @Test
    void everyDrawIsOneOfTheEntries() {
        ProbabilityMap<String> map = new ProbabilityMap<>(Map.of("a", 1.0, "b", 1.0));

        for (int draw = 0; draw < 500; draw++) {
            String picked = map.get();
            assertTrue("a".equals(picked) || "b".equals(picked), "picked " + picked);
        }
    }

    @Test
    void aSinglePositiveWeightIsAlwaysThatEntry() {
        ProbabilityMap<String> map = new ProbabilityMap<>(Map.of("only", 7.5));

        for (int draw = 0; draw < 100; draw++) {
            assertEquals("only", map.get());
        }
    }

    @Test
    void anEmptyMapThrows() {
        // With nothing in the map the total is 0, and nextDouble(0, 0) rejects a zero-width range
        // before the map is consulted — so the throw comes from the draw, not from higherEntry.
        ProbabilityMap<String> map = new ProbabilityMap<>(Map.of());

        assertEquals(0, map.size());
        assertThrows(IllegalArgumentException.class, map::get);
    }

    @Test
    void theBuilderFeedsTheSameLayout() {
        ProbabilityMap<PollenColor> map = new ProbabilityMap.Builder<PollenColor>()
                .put(1.45, PollenColor.WHITE)
                .put(2.45, PollenColor.RED)
                .build();

        assertEquals(3.9, map.getSum(), 1e-9);
        assertEquals(2, map.size());
    }

    @Test
    void probableSeedsAList() {
        ProbabilityMap<String> map = new ProbabilityMap<>(List.of(
                new FixedProbability("a", 3.0),
                new FixedProbability("never", 0.0),
                new FixedProbability("b", 1.0)));

        assertEquals(2, map.size());
        assertEquals(4.0, map.getSum(), 1e-9);
    }

    private record FixedProbability(String id, double probability) implements Probable {

        @Override
        public double getProbability() {
            return probability;
        }

    }

}
