package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeRandomUtilsTest {

    /**
     * {@code TimeUtil.currentTimeMillis} is a global mutable seam. Pinning the
     * clock is the only way these assertions are deterministic, and restoring it
     * keeps a pinned clock from leaking into {@code TimeUtilTest} or the plugin
     * suite.
     */
    @AfterEach
    void restoreWallClock() {
        TimeUtil.currentTimeMillis = -1;
    }

    private static final List<String> THREE = Arrays.asList("a", "b", "c");

    @Test
    void getElementIndexesTheListOnTheCurrentBucket() {
        // 3_600_000ms / 1000 / 3 = bucket 1200, and 1200 % 3 == 0.
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals("a", TimeRandomUtils.getElement(THREE));
    }

    @Test
    void indexArgumentOffsetsTheBucketPhase() {
        // Same instant for every call; only the per-bee phase offset differs.
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals("a", TimeRandomUtils.getElement(THREE, 0));
        assertEquals("b", TimeRandomUtils.getElement(THREE, 1));
        assertEquals("c", TimeRandomUtils.getElement(THREE, 2));
    }

    @Test
    void indexArgumentWrapsAroundTheList() {
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals("a", TimeRandomUtils.getElement(THREE, 3));
        assertEquals("b", TimeRandomUtils.getElement(THREE, 4));
    }

    @Test
    void everyIndexSelectsASlotRatherThanThrowing() {
        // The point of the Math.abs after the modulo: a large phase offset must
        // still land inside the list instead of throwing IndexOutOfBounds.
        TimeUtil.currentTimeMillis = 3_600_000L;
        for (int index = 0; index < 500; index++) {
            String picked = TimeRandomUtils.getElement(THREE, index);
            assertTrue(THREE.contains(picked), "index " + index + " produced " + picked);
        }
    }

    @Test
    void pickIsStableWithinOneBucketAndMovesOnTheNext() {
        TimeUtil.currentTimeMillis = 3_600_000L;
        String first = TimeRandomUtils.getElement(THREE, 1);
        // Same 3-second window, one millisecond later: same cell.
        TimeUtil.currentTimeMillis = 3_602_999L;
        assertEquals(first, TimeRandomUtils.getElement(THREE, 1));
        // Next window: bucket 1201, so (1201 + 1) % 3 == 2.
        TimeUtil.currentTimeMillis = 3_603_000L;
        assertEquals("c", TimeRandomUtils.getElement(THREE, 1));
    }

    @Test
    void allBeesShareOneBucketBoundary() {
        // Every bee re-picks on the same instant regardless of its phase offset.
        // That synchronisation is the behaviour Task 7's swarm depends on.
        TimeUtil.currentTimeMillis = 3_599_999L;
        long before = TimeUtil._3sec();
        TimeUtil.currentTimeMillis = 3_600_000L;
        long after = TimeUtil._3sec();
        assertEquals(before + 1, after);
    }

    @Test
    void worksWithSingletonsAndLargeLists() {
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals("only", TimeRandomUtils.getElement(Collections.singletonList("only"), 7));

        List<Integer> big = new ArrayList<>();
        for (int i = 0; i < 1_000; i++) {
            big.add(i);
        }
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals(Integer.valueOf(200), TimeRandomUtils.getElement(big, 0));
    }

    @Test
    void emptyListStillThrowsArithmeticException() {
        // Preserved monolith behaviour: `current % 0`. Documented, not repaired —
        // changing the exception type in a port task is a behaviour change.
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertThrows(ArithmeticException.class,
                () -> TimeRandomUtils.getElement(Collections.<String>emptyList(), 0));
    }

}
