package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The cylinder expansion, which replaces the monolith's {@code CylinderBB.getBlocks()}.
 *
 * <p>The three-dimensional distance test is the load-bearing part: it is the monolith's, it is
 * surprising, and a "fix" to it would silently resize every field.
 */
class FieldAreaTest {

    private static FieldArea area(double radius, double height) {
        return new FieldArea("w", new V3(0, 64, 0), radius, height);
    }

    private static boolean contains(FieldArea area, int x, int y, int z) {
        return area.positions().stream()
                .anyMatch(position -> position.x() == x && position.y() == y && position.z() == z);
    }

    @Test
    void heightZeroIsASingleLayer() {
        assertEquals(1, area(1, 0).positions().stream().map(FieldPosition::y).distinct().count());
    }

    @Test
    void heightOneIsThreeLayers() {
        // The monolith looped y from -height to +height inclusive, so "height 1" is three layers.
        assertEquals(3, area(1, 1).positions().stream().map(FieldPosition::y).distinct().count());
    }

    @Test
    void theDistanceTestIsThreeDimensional() {
        // x^2 + 0^2 + 0^2 == 4 <= 4 at the centre layer, but x^2 + 1^2 + 0^2 == 5 > 4 one layer up.
        // A two-dimensional test would have included the rim at every height; this is the monolith's
        // behaviour, and changing it would change every field's size.
        assertTrue(contains(area(2, 1), 2, 64, 0), "on the radius, at the centre layer");
        assertTrue(contains(area(2, 1), 0, 65, 0), "directly above the centre");
        assertFalse(contains(area(2, 1), 2, 65, 0), "the rim one layer up is eaten away");
    }

    @Test
    void theRadiusIsCountedInWholeBlocks() {
        // radius 2.9 casts to 2 for the loop bounds but keeps 2.9^2 for the test, so the rim block
        // at x = 2 still qualifies. This is the monolith's int cast, kept.
        assertTrue(contains(area(2.9, 0), 2, 64, 0));
        assertFalse(contains(area(2.9, 0), 3, 64, 0), "the loop never reaches x = 3");
    }

    @Test
    void theMidIsFlooredToABlock() {
        assertEquals(List.of(new FieldPosition("w", 0, 64, 0)),
                new FieldArea("w", new V3(0.9, 64.9, 0.9), 0, 0).positions());
    }

    @Test
    void positionsCarryTheWorld() {
        assertEquals("w", area(1, 0).positions().getFirst().world());
    }

    @Test
    void aZeroRadiusAreaIsASingleBlock() {
        assertEquals(1, area(0, 0).positions().size());
        assertEquals(1, area(0, 1).positions().size(),
                "still one column: every offset fails x^2 + z^2 <= 0");
    }

    @Test
    void aRadiusTwoDiscIsThirteenBlocksInLoopOrder() {
        // The monolith collected blocks into a HashSet<Block>, so its order was whatever identity
        // hash codes produced. This pins the replacement's order — x outer, then y, then z — so it
        // is a decision rather than an accident.
        assertEquals(List.of(
                new FieldPosition("w", -2, 64, 0),
                new FieldPosition("w", -1, 64, -1),
                new FieldPosition("w", -1, 64, 0),
                new FieldPosition("w", -1, 64, 1),
                new FieldPosition("w", 0, 64, -2)), area(2, 0).positions().subList(0, 5));
        assertEquals(13, area(2, 0).positions().size());
    }

    @Test
    void positionsAreImmutable() {
        List<FieldPosition> positions = area(1, 0).positions();

        assertThrows(UnsupportedOperationException.class,
                () -> positions.add(new FieldPosition("w", 0, 0, 0)));
    }

}
