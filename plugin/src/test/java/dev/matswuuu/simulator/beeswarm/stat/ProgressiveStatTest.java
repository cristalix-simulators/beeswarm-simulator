package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
     * A guard, not a gap.
     *
     * <p>{@code Stat.REGISTRY} is not the type-name lookup config binding uses - it is what
     * {@code StatDocument.from(stat)} consults to find a stat class's persisted form, and
     * {@code StatDocument.REGISTRY} holds only {@code flat} and {@code percent}. Registering
     * {@code progressive} without a {@code ProgressiveStatDocument} would leave
     * {@code getSubclass("progressive")} null, and {@code getConstructor()} on that null is a
     * {@code NullPointerException} inside the persistence path where a clear "unknown type"
     * belongs.
     *
     * <p>So {@link ProgressiveStat} stays unregistered until the registration and a
     * {@code ProgressiveStatDocument} land together. If the first assertion ever fails, the fix
     * is to add the document in the same commit - never to delete the assertion.
     */
    @Test
    void noStatClassIsRegisteredWithoutAPersistedForm() {
        assertNull(Stat.REGISTRY.getSubclass(ProgressiveStat.TYPE),
                "progressive is registered in Stat.REGISTRY with no ProgressiveStatDocument, so"
                        + " StatDocument.from() null-dereferences when it is saved. Add the"
                        + " document alongside the registration, not instead of it.");

        Set<String> persistable = StatDocument.REGISTRY.getRegistry().keySet();
        for (Map.Entry<String, Class<? extends Stat>> entry : Stat.REGISTRY.getRegistry().entrySet()) {
            assertTrue(persistable.contains(entry.getKey()),
                    "stat type '" + entry.getKey() + "' (" + entry.getValue().getSimpleName()
                            + ") is registered in Stat.REGISTRY with no StatDocument");
        }
    }

}
