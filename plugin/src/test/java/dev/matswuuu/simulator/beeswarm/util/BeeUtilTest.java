package dev.matswuuu.simulator.beeswarm.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The level curve and the speed it buys.
 *
 * <p>The numbers are the monolith's, derived from {@code e08774ee}. They are pinned as absolute
 * values because the whole point of the port is that a bee's speed is an economy input, and an
 * assertion like "faster than the default" would survive a change to every one of them.
 */
class BeeUtilTest {

    private static final float EPSILON = 1e-6F;

    @Test
    void theCurveIsTheMonoliths() {
        // The first six keys of base 10, factor 2.7, rounded: 10, 27, 73, 197, 531, 1435.
        assertEquals(List.of(0L, 10L, 27L, 73L, 197L, 531L),
                List.copyOf(BeeUtil.BOND_PER_LEVEL.keySet()).subList(0, 6));
        assertEquals(44, BeeUtil.BOND_PER_LEVEL.size(), "one entry per level, 1 through 44");
        assertEquals(1, BeeUtil.BOND_PER_LEVEL.get(0L));
        assertEquals(2, BeeUtil.BOND_PER_LEVEL.get(10L));
        assertEquals(3, BeeUtil.BOND_PER_LEVEL.get(27L));
    }

    @Test
    void theCurveSaturatesAtMaxLevelRatherThanOverflowing() {
        // 10 * 2.7^42 is about 1.3e19, past Long.MAX_VALUE. Math.round saturates, so the last key is
        // a real Long.MAX_VALUE and a bee past the final threshold is still level 44 — not wrapped
        // to a negative bond reading as level 1.
        assertEquals(Long.MAX_VALUE, BeeUtil.BOND_PER_LEVEL.lastKey());
        assertEquals(BeeUtil.MAX_LEVEL, BeeUtil.BOND_PER_LEVEL.lastEntry().getValue());
        assertEquals(BeeUtil.MAX_LEVEL, BeeUtil.getBeeLevel(Long.MAX_VALUE));
    }

    @Test
    void theCurveAscends() {
        List<Map.Entry<Long, Integer>> entries = List.copyOf(BeeUtil.BOND_PER_LEVEL.entrySet());
        for (int i = 1; i < entries.size(); i++) {
            assertTrue(entries.get(i).getKey() > entries.get(i - 1).getKey(),
                    "keys ascend at index " + i);
            assertTrue(entries.get(i).getValue() > entries.get(i - 1).getValue(),
                    "levels ascend at index " + i);
        }
    }

    @Test
    void aBondBetweenThresholdsReadsTheLowerLevel() {
        // floorEntry, not ceiling: 9 bond is short of level 2's threshold of 10.
        assertEquals(1, BeeUtil.getBeeLevel(0L));
        assertEquals(1, BeeUtil.getBeeLevel(9L));
        assertEquals(2, BeeUtil.getBeeLevel(10L));
        assertEquals(2, BeeUtil.getBeeLevel(26L));
        assertEquals(3, BeeUtil.getBeeLevel(27L));
    }

    @Test
    void aNegativeBondIsMaxLevel() {
        // floorEntry has no entry at or below a negative key and answers null, which the method
        // turns into MAX_LEVEL. ServerBee clamps a negative bond before calling, so this is the
        // second of two spellings of "off the end of the curve".
        assertEquals(BeeUtil.MAX_LEVEL, BeeUtil.getBeeLevel(-1L));
        assertEquals(BeeUtil.MAX_LEVEL, BeeUtil.getBeeLevel(Long.MIN_VALUE));
    }

    @Test
    void speedIsTheMonolithsFormula() {
        // DEFAULT_SPEED + level / (gifted ? 700 : 900), to the float.
        assertEquals(0.04F + 1 / 900F, BeeUtil.getSpeed(1, false), EPSILON);
        assertEquals(0.04F + 44 / 900F, BeeUtil.getSpeed(44, false), EPSILON);
        assertEquals(0.04F + 44 / 700F, BeeUtil.getSpeed(44, true), EPSILON);
    }

    @Test
    void speedStartsAtTheDefaultAndRisesWithLevel() {
        assertEquals(0.04F, BeeUtil.getSpeed(0, false), EPSILON);
        for (int level = 1; level <= BeeUtil.MAX_LEVEL; level++) {
            assertTrue(BeeUtil.getSpeed(level, false) > BeeUtil.getSpeed(level - 1, false),
                    "speed rises at level " + level);
            assertTrue(BeeUtil.getSpeed(level, true) > BeeUtil.getSpeed(level, false),
                    "gifting is worth speed at level " + level);
        }
    }

    /**
     * The magnitude of what not porting this cost. The step is {@code speed + 0.5}, so the ratio of
     * steps is the ratio of per-second travel, and therefore of arrival rate and income.
     */
    @Test
    void aMaxLevelBeeIsNinePercentFasterThanOneLeftAtTheDefaultSpeed() {
        float defaultStep = 0.04F + 0.5F;
        assertEquals(0.53999999F, defaultStep, 1e-6F);

        assertEquals(0.58888888F, BeeUtil.getSpeed(44, false) + 0.5F, 1e-6F);
        assertEquals(0.60285713F, BeeUtil.getSpeed(44, true) + 0.5F, 1e-6F);

        double nonGifted = (BeeUtil.getSpeed(44, false) + 0.5F) / defaultStep - 1.0;
        double gifted = (BeeUtil.getSpeed(44, true) + 0.5F) / defaultStep - 1.0;
        assertEquals(0.0905, nonGifted, 0.001);
        assertEquals(0.1164, gifted, 0.001);
    }

    /**
     * The monolith's map is a bare {@code public static final TreeMap}: a mutable map behind a final
     * reference, so anything could {@code put} into it and silently re-level every bee on the
     * server. That is closed here.
     */
    @Test
    void theCurveCannotBeMutated() {
        assertThrows(UnsupportedOperationException.class,
                () -> BeeUtil.BOND_PER_LEVEL.put(-5L, 99));
    }

}
