package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeUtilTest {

    /**
     * {@code currentTimeMillis} is a global mutable seam. Every test sets it and
     * every test restores it, so this class cannot leak a pinned clock into
     * {@code TimeRandomUtilsTest}, {@code V3Test}, or the plugin suite.
     */
    @AfterEach
    void restoreWallClock() {
        TimeUtil.currentTimeMillis = -1;
    }

    @Test
    void millisReturnsPinnedValueWhenNotSentinel() {
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals(3_600_000L, TimeUtil.millis());
    }

    @Test
    void millisFallsBackToWallClockAtSentinel() {
        TimeUtil.currentTimeMillis = -1;
        long before = System.currentTimeMillis();
        long actual = TimeUtil.millis();
        assertTrue(actual >= before, "expected " + actual + " >= " + before);
        assertTrue(actual <= System.currentTimeMillis(), "clock went backwards");
    }

    @Test
    void secondsTruncatesMilliseconds() {
        TimeUtil.currentTimeMillis = 3_600_999L;
        assertEquals(3_600L, TimeUtil.seconds());
    }

    @Test
    void threeSecIsThreeSecondBucket() {
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals(1_200L, TimeUtil._3sec());
    }

    @Test
    void threeSecWindowBoundaries() {
        // The bucket derives from truncated seconds, so every millisecond value
        // inside one 3-second window shares a single bucket...
        TimeUtil.currentTimeMillis = 3_600_000L;
        assertEquals(1_200L, TimeUtil._3sec());
        TimeUtil.currentTimeMillis = 3_602_999L;
        assertEquals(1_200L, TimeUtil._3sec());
        // ...the window before it is one lower...
        TimeUtil.currentTimeMillis = 3_599_999L;
        assertEquals(1_199L, TimeUtil._3sec());
        // ...and the next window is one higher. Every bee re-picks on these
        // boundaries, so they are the load-bearing part of the contract.
        TimeUtil.currentTimeMillis = 3_603_000L;
        assertEquals(1_201L, TimeUtil._3sec());
    }

    @Test
    void threeSecWindowIndexIsTheBucketValue() {
        // At the start of window n, _3sec() is exactly n.
        for (long window = 0; window < 60; window++) {
            TimeUtil.currentTimeMillis = window * 3_000L;
            assertEquals(window, TimeUtil._3sec(), "at window " + window);
        }
    }

    @Test
    void getMoscowTimeFormatsAsUtcPlusThree() {
        // Moscow was UTC+3 at the epoch, and the format string is the monolith's,
        // unpinned by any locale. Locks the shape so a refactor cannot silently
        // reformat HUD or scoreboard timestamps.
        assertEquals("1970-01-01 03:00:00", TimeUtil.getMoscowTime(0L));
    }

}
