package dev.matswuuu.simulator.beeswarm.util;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The disc arithmetic behind {@code patches-collect}, and the only place in this repository that
 * derives it.
 *
 * <p>Two numbers decide everything: the flame's {@code 9} and the bubble's {@code 29}. Both reach
 * through this class, so both subsystems' real reach is asserted here rather than twice — once per
 * caller, and once in the config header, which is prose.
 */
class PatchUtilTest {

    private static final FieldPosition CENTRE = new FieldPosition("world", 10, 64, -3);

    @Nested
    @DisplayName("the two shipped counts")
    class ShippedCounts {

        /**
         * {@code 9} is a perfect square, so {@code sqrt(9) == 3.0}, the fractional part is exactly
         * zero and the four extra axis blocks are <b>not</b> added. The radius is
         * {@code ((int) 3.0 - 1) / 2 == 1} — a disc of five.
         */
        @Test
        void nineIsAFiveBlockDiscAndAddsNothing() {
            List<FieldPosition> blocks = PatchUtil.surroundingPatches(9, CENTRE);

            assertEquals(5, blocks.size(), "radius-1 flat disc: the centre plus four neighbours");
            assertTrue(blocks.contains(CENTRE), "the centre is in its own disc");
            assertEquals(5, blocks.stream().distinct().count(), "the disc has no duplicates");
        }

        /**
         * {@code 29} is not a square: {@code sqrt(29) = 5.385}, so the radius is
         * {@code ((int) 5.385 - 1) / 2 == 2} — a disc of thirteen — and the fractional part is
         * non-zero, so the radius becomes three and four axis blocks are added.
         *
         * <p>Thirteen plus four is <b>seventeen</b>, which is the whole design difference between a
         * bubble and a flame: a wide one-shot gather against a narrow four-second one.
         */
        @Test
        void twentyNineIsSeventeenBlocksAndReachesFurtherThanTheFlames() {
            List<FieldPosition> blocks = PatchUtil.surroundingPatches(29, CENTRE);

            assertEquals(17, blocks.size(),
                    "radius-2 disc of 13, plus the four axis neighbours at the bumped radius of 3");
            assertTrue(blocks.contains(new FieldPosition("world", 13, 64, -3)), "east arm");
            assertTrue(blocks.contains(new FieldPosition("world", 7, 64, -3)), "west arm");
            assertTrue(blocks.contains(new FieldPosition("world", 10, 64, 0)), "south arm");
            assertTrue(blocks.contains(new FieldPosition("world", 10, 64, -6)), "north arm");
        }

        /** The two must not be the same shape, or the doc claim about them is false. */
        @Test
        void theBubbleReachesEveryBlockTheFlameDoesAndMore() {
            List<FieldPosition> flame = PatchUtil.surroundingPatches(9, CENTRE);
            List<FieldPosition> bubble = PatchUtil.surroundingPatches(29, CENTRE);

            assertTrue(bubble.containsAll(flame),
                    "every block a flame collects from, a bubble collects from too");
            assertTrue(bubble.size() > flame.size());
        }
    }

    @Nested
    @DisplayName("the arithmetic itself")
    class Arithmetic {

        /** The disc is <b>flat</b>, and this is the assertion that says so. */
        @Test
        void theDiscIsFlatAtTheCentresOwnY() {
            for (FieldPosition block : PatchUtil.surroundingPatches(29, CENTRE)) {
                assertEquals(CENTRE.y(), block.y(),
                        "a field's flowers are all at one y, so a vertical radius would find nothing");
            }
        }

        /** Corner of a radius-2 disc: {@code 2^2 + 2^2 = 8 > 4}, so it is outside. */
        @Test
        void theCornerOfTheDiscIsExcluded() {
            List<FieldPosition> blocks = PatchUtil.surroundingPatches(29, CENTRE);

            assertFalse(blocks.contains(new FieldPosition("world", 12, 64, -1)),
                    "dx=2, dz=2 is 8 squared, outside a radius of 2");
        }

        /** A point on the edge: {@code 2^2 + 0^2 = 4}, which is <b>inside</b> — the bound is not exclusive. */
        @Test
        void theEdgeOfTheDiscIsIncluded() {
            assertTrue(PatchUtil.surroundingPatches(29, CENTRE)
                    .contains(new FieldPosition("world", 12, 64, -3)),
                    "dx=2, dz=0 is exactly the radius, and the test is dx^2 + dz^2 <= r^2");
        }

        /** The world never changes: a disc is a set of blocks in one world, not a translation across worlds. */
        @Test
        void everyBlockStaysInTheCentresWorld() {
            for (FieldPosition block : PatchUtil.surroundingPatches(29, CENTRE)) {
                assertEquals(CENTRE.world(), block.world());
            }
        }

        /** The result is a fresh list every call, so a caller cannot corrupt the next one. */
        @Test
        void theResultIsAFreshModifiableList() {
            List<FieldPosition> first = PatchUtil.surroundingPatches(9, CENTRE);
            first.clear();

            assertEquals(5, PatchUtil.surroundingPatches(9, CENTRE).size(),
                    "clearing one caller's list must not shrink the next caller's");
        }
    }

    @Nested
    @DisplayName("the degenerate counts")
    class DegenerateCounts {

        /**
         * {@code 0} is the centre block alone, and that is the monolith's arithmetic rather than an
         * edge case somebody tidied: {@code sqrt(0) == 0.0}, {@code ((int) 0.0 - 1) / 2 == 0} in
         * Java's truncating division, and a radius-0 volume is the single block.
         *
         * <p>It is worth a test because "no patches" reading as "collect from nowhere" would be the
         * sensible-looking answer and would silently make a flame worthless.
         */
        @Test
        void zeroIsTheCentreBlockAndNotNothing() {
            assertEquals(List.of(CENTRE), PatchUtil.surroundingPatches(0, CENTRE));
        }

        /**
         * A negative count gives {@code NaN}, which casts to {@code 0} and whose fractional part
         * compares false — so it lands on the same single block.
         *
         * <p>Both configurations refuse a negative {@code patchesCollect} with
         * {@code @PositiveOrZero}, so this is a statement about the arithmetic and not about a
         * reachable input. Documenting it beats leaving it as a coincidence.
         */
        @Test
        void aNegativeCountIsAlsoTheCentreBlock() {
            assertEquals(List.of(CENTRE), PatchUtil.surroundingPatches(-4, CENTRE));
        }
    }

    /** The one offset helper, exercised through the disc rather than directly. */
    @Test
    void offsetKeepsTheYAndShiftsTheOtherTwoAxes() {
        assertEquals(new FieldPosition("world", 11, 64, -4), PatchUtil.offset(CENTRE, 1, -1));
    }

}
