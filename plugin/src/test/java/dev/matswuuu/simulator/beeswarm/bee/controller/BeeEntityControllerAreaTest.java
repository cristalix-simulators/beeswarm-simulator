package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BeeEntityController#getArea} fixes which bee occupies which swarm cell, because
 * {@code move} picks a cell with {@code TimeRandomUtils.getElement(positions, beeIndex)} and
 * {@code positions} is that list.
 *
 * <p><b>This is a deliberate behaviour change from the monolith.</b> The monolith sorted by
 * {@code V3::hashCode}. {@code V3} has no {@code equals}/{@code hashCode} — see its class comment —
 * so that sort was by <em>identity</em> hash code, i.e. effectively unordered and different on
 * every JVM run. The sort is now explicit: x ascending, then z ascending. Every bee that relies on
 * this port is server-side and the client chain is out of scope for Wave 1, so there is nothing
 * left to desynchronise; what the explicit order buys is a swarm formation that is at least
 * reproducible, and a test that fails loudly if anyone changes it.
 */
class BeeEntityControllerAreaTest {

    @Test
    void areaIsSizedAsTheMonolithComputedIt() {
        // (int) Math.sqrt(50 / 2D) == (int) 5.0 == 5, then x and z each run -5..4 inclusive:
        // 10 * 10 == 100 cells, not 50.
        assertEquals(100, BeeEntityController.getArea(5).size());
        assertEquals(64, BeeEntityController.getArea(4).size());
        assertEquals(0, BeeEntityController.getArea(0).size());
    }

    @Test
    void areaIsDeterministicAcrossCalls() {
        TestBees.assertSameComponents(BeeEntityController.getArea(5), BeeEntityController.getArea(5));
    }

    @Test
    void areaIsSortedByXThenZ() {
        List<V3> area = BeeEntityController.getArea(5);
        for (int i = 1; i < area.size(); i++) {
            V3 previous = area.get(i - 1);
            V3 current = area.get(i);
            boolean ordered = previous.getX() < current.getX()
                    || (previous.getX() == current.getX() && previous.getZ() <= current.getZ());
            assertTrue(ordered, "unsorted at " + i + ": " + previous + " then " + current);
        }
    }

    /**
     * The literal order, so a refactor that keeps the list sorted by something else — or keeps it
     * x-then-z but changes the cell set — fails here rather than silently reshaping the swarm.
     */
    @Test
    void areaOrderIsTheRecordedOne() {
        List<V3> area = BeeEntityController.getArea(5);
        assertCell(area, 0, -5, -5);
        assertCell(area, 9, -5, 4);
        assertCell(area, 10, -4, -5);
        assertCell(area, 50, 0, -5);
        assertCell(area, 59, 0, 4);
        assertCell(area, 60, 1, -5);
        assertCell(area, 99, 4, 4);

        for (int i = 0; i < area.size(); i++) {
            assertCell(area, i, -5 + (i / 10), -5 + (i % 10));
        }
    }

    private static void assertCell(List<V3> area, int index, double x, double z) {
        V3 cell = area.get(index);
        assertAll("cell " + index + " is " + cell,
                () -> assertEquals(x, cell.getX(), "x"),
                () -> assertEquals(0.0, cell.getY(), "y"),
                () -> assertEquals(z, cell.getZ(), "z"));
    }

    /**
     * Every call must hand back its own instances. {@code BeeEntityController.positions} holds one
     * of these lists for the controller's whole life and {@code move} mutates a <em>copy</em> of
     * the chosen cell; if two calls shared instances, one player's swarm could be moved by
     * another's controller.
     */
    @Test
    void eachCallReturnsItsOwnInstances() {
        List<V3> first = BeeEntityController.getArea(5);
        List<V3> second = BeeEntityController.getArea(5);

        assertNotSame(first, second);
        Set<V3> distinct = new HashSet<>(first);
        assertEquals(first.size(), distinct.size(), "getArea handed out a repeated instance");
        first.get(0).set(99, 99, 99);
        assertEquals(-5.0, second.get(0).getX());
    }

}
