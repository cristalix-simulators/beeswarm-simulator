package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The conversion zone's geometry, and the absent-point contract.
 *
 * <p>Every number here is the monolith's and is asserted against the resolved
 * {@code gg.cristalix:wada:4.18.1} jar rather than against the builder's surface, because the whole
 * claim of this class is that the box was <em>reproduced</em>: {@link HiveZone} does not use a Wada
 * {@code Zone} (its collision path goes through the client-mod loader's world-object manager), so the
 * arithmetic that Wada's {@code Zone.makeBoundingBox()} would have performed is performed here and
 * has to be pinned by something.
 *
 * <p><b>No Bukkit and no world service.</b> The classes behind the real read —
 * {@code dev.matswuuu.world.BaseWorld}, {@code WorldPoint} — need
 * {@code ru.cristalix.core:bukkit-api}, which this module's test classpath must not carry, and
 * {@code WorldVectors.adjustLocation} is behind them. That is why {@link HiveZone} takes an already
 * extracted point; see its class comment. The world read itself is therefore compile-checked and
 * unverified at runtime, the same limit {@code WorldHiveSlots} records and states.
 */
class HiveZoneTest {

    private static final String WORLD = "apiary";

    /**
     * The point the map declares, as a test fixture.
     *
     * <p>Whole numbers on purpose: the block-centre offset is {@code +0.5}, so an odd point makes the
     * box's bounds half-integers and a boundary assertion reads as {@code 12.875} rather than as
     * "the edge of the zone".
     */
    private static final V3 POINT = new V3(10, 64, 20);

    private static final HiveZone ZONE = new HiveZone(WORLD, POINT);

    // ---------------------------------------------------------------- the constants

    /**
     * The three literals, asserted individually because a wrong one is invisible in a geometry test
     * that derives its own expectations from the same constants.
     *
     * <p>{@code size} is a Wada <b>width</b>: {@code Zone.makeBoundingBox()} halves it before
     * building the {@code AxisAlignedBB}, so reproducing the zone with {@code 4.75} as a half-extent
     * would make it 9.5 blocks wide instead of 4.75 and every boundary case below would still pass
     * against a re-derived expectation. {@code POINT_NAME} is the monolith's
     * {@code requireLocation("hiveconvert")} literal, and the world-service read is a map lookup by
     * that exact string.
     */
    @Test
    void theZoneConstantsAreTheMonoliths() {
        assertEquals("hiveconvert", HiveZone.POINT_NAME,
                "the monolith's HiveManager.init read requireLocation(\"hiveconvert\")");
        assertEquals(2.375, HiveZone.HALF_WIDTH, 1e-12,
                "Zone.builder().size(4.75) is a WIDTH: makeBoundingBox halves it before offsetting "
                        + "the AxisAlignedBB, so the half-extent is 2.375 and not 4.75");
        assertEquals(3.0, HiveZone.HEIGHT, 0.0, "Zone.builder().height(3)");
        assertEquals(0.5, HiveZone.CENTRE_OFFSET, 0.0,
                "the monolith offset the point by (0.5, 0, 0.5) - the block centre, not the corner");
    }

    // ---------------------------------------------------------------- the box

    /**
     * The point itself is inside, which is the assertion that would fail first if the box were built
     * around the block <em>corner</em> rather than its centre.
     */
    @Test
    void thePointItselfIsInsideTheZone() {
        assertTrue(ZONE.contains(WORLD, POINT),
                "the point names the block the zone is built around, so it is inside it");
    }

    @Test
    void theBlockCentreIsInsideTheZone() {
        assertTrue(ZONE.contains(WORLD, new V3(10.5, 64, 20.5)),
                "the monolith's +0.5 offset puts the box's origin at the block centre, and that is the "
                        + "middle of the zone");
    }

    /**
     * Each of the six faces, on both sides.
     *
     * <p>Written as six separate assertions rather than a loop over a table so a failure names the
     * face, and <b>boundary-inclusive</b> on the way out: Wada's {@code AxisAlignedBB} collision
     * query is inclusive on every bound, so a player exactly on the edge was inside the monolith's
     * zone and is inside this one. The outward cases sit a hundredth past each face, which is well
     * clear of any floating-point slack and still tiny enough that a wrong half-width cannot hide
     * behind it.
     */
    @Test
    void everyFaceIsInclusiveAndTheOutsideIsOutside() {
        double half = HiveZone.HALF_WIDTH;
        double centreX = POINT.getX() + HiveZone.CENTRE_OFFSET;
        double centreZ = POINT.getZ() + HiveZone.CENTRE_OFFSET;
        double base = POINT.getY();

        // Horizontal, on the boundary and just past it.
        assertTrue(ZONE.contains(WORLD, new V3(centreX - half, base, centreZ)),
                "exactly on the -x face is inside, because AxisAlignedBB is inclusive");
        assertFalse(ZONE.contains(WORLD, new V3(centreX - half - 0.01, base, centreZ)),
                "a hundredth past the -x face is outside");
        assertTrue(ZONE.contains(WORLD, new V3(centreX + half, base, centreZ)),
                "exactly on the +x face is inside");
        assertFalse(ZONE.contains(WORLD, new V3(centreX + half + 0.01, base, centreZ)),
                "a hundredth past the +x face is outside");

        assertTrue(ZONE.contains(WORLD, new V3(centreX, base, centreZ - half)),
                "exactly on the -z face is inside");
        assertFalse(ZONE.contains(WORLD, new V3(centreX, base, centreZ - half - 0.01)),
                "a hundredth past the -z face is outside");
        assertTrue(ZONE.contains(WORLD, new V3(centreX, base, centreZ + half)),
                "exactly on the +z face is inside");
        assertFalse(ZONE.contains(WORLD, new V3(centreX, base, centreZ + half + 0.01)),
                "a hundredth past the +z face is outside");

        // Vertical. Wada's box starts at the location's own y and grows UP by the height, so the
        // floor is the point's y and there is nothing below it - a player at the block underneath is
        // outside, and that asymmetry is the monolith's.
        assertTrue(ZONE.contains(WORLD, new V3(centreX, base, centreZ)), "the floor is inside");
        assertTrue(ZONE.contains(WORLD, new V3(centreX, base + HiveZone.HEIGHT, centreZ)),
                "the ceiling is inside, and it is 3 above the point");
        assertFalse(ZONE.contains(WORLD, new V3(centreX, base + HiveZone.HEIGHT + 0.01, centreZ)),
                "a hundredth above the ceiling is outside");
        assertFalse(ZONE.contains(WORLD, new V3(centreX, base - 0.01, centreZ)),
                "a hundredth below the floor is outside: the box grows upward only, which is what "
                        + "Zone.makeBoundingBox builds (y, y + height) and not (y - height, y)");
    }

    /**
     * The world check, and the reason it is not an optimisation.
     *
     * <p>A {@link V3} is three bare doubles with no world in it, so a player standing at exactly the
     * same coordinates in a different simulator world satisfies the box. The monolith's Wada zone
     * was bound to a {@code Location} and therefore to one world, so this is a faithfulness
     * requirement and not a hardening measure: without it, adding a second world with an apiary at
     * the same coordinates would let its players convert at a hive that is not theirs.
     */
    @Test
    void aPlayerInAnotherWorldIsNotInTheZone() {
        assertFalse(ZONE.contains("some-other-world", POINT),
                "the same coordinates in a different world is a different place");
        assertFalse(ZONE.contains(null, POINT),
                "and a player the platform has not placed in a world is in none of them");
    }

    // ---------------------------------------------------------------- the absent point

    /**
     * A map that declares no {@code hiveconvert} point is a zone that never matches, and the class
     * still answers every question.
     *
     * <p>This is the case slice 4 settled and this slice implements. The monolith called
     * {@code requireLocation("hiveconvert")}, which is a thin wrapper over
     * {@code BaseWorld.getPoint(...).orElseThrow()} and throws
     * {@code IllegalStateException("No location found for %s")} — verified in the resolved
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar. Here the construction happens inside
     * {@code registerBeans()}, before {@code postInit()} has started the bee tick, so that throw
     * would take the plugin down over a map annotation. The absent case must therefore be a no-op
     * that a running server survives, and {@link #anAbsentZoneMakesEveryPredicateAnswerFalse} is
     * the other half of it.
     */
    @Test
    void aMapWithNoPointIsAbsentRatherThanFatal() {
        HiveZone absent = new HiveZone((HiveZone.Resolved) null);

        assertFalse(absent.isPresent());
        assertNull(absent.worldId(),
                "there is no world to name, so there is nothing for a caller to read");
        assertFalse(absent.contains(WORLD, POINT),
                "and nothing is ever inside it, which is what makes the trigger a no-op");
    }

    /** The present/absent pair is the only difference, so a present zone is a strictly bigger answer. */
    @Test
    void aPresentZoneIsTheSameObjectWithThePointFilledIn() {
        assertTrue(ZONE.isPresent());
        assertEquals(WORLD, ZONE.worldId());
        assertTrue(ZONE.contains(WORLD, POINT));
    }

    /**
     * A player at no known position is outside.
     *
     * <p>{@code null} is a real answer rather than a failure: the platform's
     * {@code ZoneIntersectionListener.getPlayers()} walks a snapshot of
     * {@code Bukkit.getOnlinePlayers()} and a player can quit between the snapshot and the position
     * lookup. Unboxed, that would be an NPE inside a Bukkit task with no guard on it.
     */
    @Test
    void anUnplaceablePlayerIsOutside() {
        assertFalse(ZONE.contains(WORLD, null),
                "no position is not a position inside the zone");
    }

}
