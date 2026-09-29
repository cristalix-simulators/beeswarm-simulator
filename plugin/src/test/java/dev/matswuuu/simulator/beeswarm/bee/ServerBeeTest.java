package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The runtime half of a bee: what it reads off the persisted entry, and what it holds that the
 * entry deliberately does not.
 */
class ServerBeeTest {

    private static final double EPSILON = 1e-6;

    private static BeeSwarmPlayer.BeeEntry entry(String type, int level, long bond) {
        return new BeeSwarmPlayer.BeeEntry(type, level, bond);
    }

    @Test
    void levelComesFromBondAndIgnoresTheStoredLevel() {
        // A bee stored as level 1 with 197 bond is level 5 by the curve. The monolith's Bee did the
        // same thing — its own getLevel() was BeeUtil.getBeeLevel(bond) and never read the field —
        // and the stored level is a snapshot for the player's benefit, not the authority.
        ServerBee bee = new ServerBee(entry("basic", 1, 197L));

        assertEquals(5, bee.getLevel());
        assertEquals(5, BeeUtil.getBeeLevel(197L));
    }

    @Test
    void theStoredLevelIsWhatTheCurveSaysForANormalBee() {
        // The ordinary case, so the disagreement above is a fact about the curve and not a bug in
        // the port: a bee stored consistently reads back the same level.
        for (long bond : new long[]{0L, 10L, 27L, 197L, 555_906L}) {
            int expected = BeeUtil.getBeeLevel(bond);
            ServerBee bee = new ServerBee(entry("basic", expected, bond));
            assertEquals(expected, bee.getLevel(), "bond " + bond);
        }
    }

    @Test
    void aNegativeBondIsClampedWithoutMutatingTheEntry() {
        BeeSwarmPlayer.BeeEntry stored = entry("basic", 1, -50L);
        ServerBee bee = new ServerBee(stored);

        assertEquals(Long.MAX_VALUE, bee.getBond(), "read back as max, as the monolith's Bee did");
        assertEquals(BeeUtil.MAX_LEVEL, bee.getLevel());
        assertEquals(-50L, stored.getBond(),
                "and the persisted value is untouched: the monolith wrote the clamp back into the "
                        + "document, which would have laundered a corrupt bond into a permanent one");
    }

    @Test
    void speedFollowsTheLevelCurve() {
        // The reason BeeUtil exists: left at DEFAULT_SPEED every bee moves at 0.04 regardless of
        // level, which is 9% less travel at level 44 and therefore 9% less of everything.
        // Long.MAX_VALUE bond, not 1_000_000: floorEntry(1e6) is level 13 on this curve.
        ServerBee levelOne = new ServerBee(entry("basic", 1, 0L));
        ServerBee maxLevel = new ServerBee(entry("basic", BeeUtil.MAX_LEVEL, Long.MAX_VALUE));

        assertEquals(1, levelOne.getLevel());
        assertEquals(BeeUtil.MAX_LEVEL, maxLevel.getLevel());
        assertEquals(BeeUtil.getSpeed(1, false), levelOne.getSpeed(), EPSILON);
        assertEquals(BeeUtil.getSpeed(BeeUtil.MAX_LEVEL, false), maxLevel.getSpeed(), EPSILON);
        assertTrue(maxLevel.getSpeed() > levelOne.getSpeed());
        assertTrue(maxLevel.getSpeed() > EntityBee.DEFAULT_SPEED,
                "not the default, which is the value the port would have defaulted to");
    }

    /**
     * A constant, not a gap with a cost: gifting is granted by the {@code inspire} ability and by
     * the bee-type config, neither of which is ported, so no bee can be gifted and there is nothing
     * for this to be wrong about. The assertion exists so that the wave which adds gifting has to
     * change the test rather than leave it green while the speed silently stays the slow branch.
     */
    @Test
    void noBeeIsGiftedUntilTheConfigThatGrantsItExists() {
        assertFalse(new ServerBee(entry("basic", 44, 0L)).isGifted());
    }

    @Test
    void identityBindingDistinguishesTwoBeesWithIdenticalStats() {
        // BeeEntry is a Lombok @Data, so two bees of the same type and level are equal(). The tick
        // loop must still tell them apart, or replacing one would silently hand it the other's
        // mid-flight position.
        BeeSwarmPlayer.BeeEntry first = entry("basic", 5, 197L);
        BeeSwarmPlayer.BeeEntry second = entry("basic", 5, 197L);

        assertEquals(first, second, "the two entries really are equal");
        assertTrue(new ServerBee(first).isBoundTo(first));
        assertFalse(new ServerBee(first).isBoundTo(second),
                "and binding is by identity, not by equality");
    }

    @Test
    void theAccessorsHandBackTheLiveVector() {
        // EntityBee's documented contract: no defensive copies, because the chain copies before
        // mutating and a copy per accessor would allocate per tick per bee for nothing.
        ServerBee bee = new ServerBee(entry("basic", 1, 0L));
        V3 position = new V3(1, 2, 3);
        bee.setPosition(position);

        assertSame(position, bee.getPosition());
        assertSame(bee.getEntry(), bee.getEntry());
    }

    @Test
    void aFreshBeeHasNoFlightState() {
        // The tick loop seeds the position from the player, so null before the first pass is the
        // contract rather than a gap.
        ServerBee bee = new ServerBee(entry("basic", 1, 0L));

        assertEquals(null, bee.getPosition());
        assertEquals(null, bee.getPrevPosition());
        assertEquals(null, bee.getTarget());
        assertEquals(0F, bee.getYaw());
        assertEquals(0F, bee.getPitch());
    }

}
