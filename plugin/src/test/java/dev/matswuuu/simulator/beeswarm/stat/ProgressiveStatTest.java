package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressiveStatTest {

    private static final double EPSILON = 1e-6;

    /**
     * {@code numbers} starts empty, not with a zero entry. Seeding a 0 would make
     * {@code remove} leave a stray 0 behind and let "removal undoes an addition" pass
     * for the wrong reason.
     */
    private ProgressiveStat stat() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName("TEST");
        stat.setValue(0);
        return stat;
    }

    /** The curve {@code x / (1 + 1.3x)} approaches 1 asymptotically and never reaches it. */
    @Test
    void curveSaturatesBelowOne() {
        ProgressiveStat stat = stat();
        for (int i = 0; i < 10; i++) {
            stat.add(1.0);
        }
        assertTrue(stat.getValue() > 0);
        assertTrue(stat.getValue() < 1.0, "curve must not reach 1.0, got " + stat.getValue());
    }

    @Test
    void firstUnitYieldsOneOverTwoPointThree() {
        ProgressiveStat stat = stat();
        stat.add(1.0);
        assertEquals(1.0 / 2.3, stat.getValue(), EPSILON);
    }

    @Test
    void removalUndoesAnAddition() {
        ProgressiveStat stat = stat();
        stat.add(2.0);
        double after = stat.getValue();
        stat.remove(2.0);
        assertEquals(0.0, stat.getValue(), EPSILON);
        assertTrue(after > 0);
    }

    /**
     * {@code remove} matches an added unit by value rather than by position, so removing
     * something that was never added changes nothing.
     */
    @Test
    void removingAnUnaddedValueIsANoOp() {
        ProgressiveStat stat = stat();
        stat.add(2.0);
        double before = stat.getValue();
        stat.remove(99.0);
        assertEquals(before, stat.getValue(), EPSILON);
    }

    /**
     * {@code Stat.REGISTRY} is how the platform's document layer
     * ({@code StatDocument.from}) maps a stat class back to a persisted {@code type}. Without
     * this entry a {@link ProgressiveStat} has no persisted form.
     */
    @Test
    void registryAcceptsTheProgressiveType() {
        assertEquals(ProgressiveStat.class, Stat.REGISTRY.getSubclass(ProgressiveStat.TYPE),
                "ProgressiveStat must be registered in Stat.REGISTRY, but it holds "
                        + Stat.REGISTRY.getRegistry().values());
    }

}
