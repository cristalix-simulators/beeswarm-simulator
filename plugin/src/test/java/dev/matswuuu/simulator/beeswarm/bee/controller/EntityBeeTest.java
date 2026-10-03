package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a bee that says nothing but its bond still gets for free.
 *
 * <p>{@link EntityBee#getLevel()} and {@link EntityBee#getSpeed()} are the monolith's {@code default}
 * methods — {@code BeeUtil.getBeeLevel(getBond())} and the speed that level buys — and they are
 * {@code default} here too. That shape is the point of this class: the fixture below implements
 * <b>only</b> the members the monolith's interface left abstract, and still flies the whole curve.
 *
 * <p>It was abstract while {@code BeeUtil} was unported, and that gap had a price: every bee moved
 * at {@link EntityBee#DEFAULT_SPEED} forever, which is 8-11% less travel at level 44 and therefore
 * 8-11% less of every arrival-gated income. The fixture is the client-side bee the abstraction was
 * really for, and it is the reason the delegation has to stay on the interface rather than on one
 * implementation.
 *
 * @see dev.matswuuu.simulator.beeswarm.util.BeeUtilTest the curve and the speed, pinned as values
 */
class EntityBeeTest {

    private static final float EPSILON = 1e-6F;

    /**
     * A bee that supplies its bond and nothing else — no level, no speed, no bond table.
     *
     * <p>Exactly the monolith's abstract set: {@code getBond}, {@code isGifted}, and the eight
     * accessors. It compiles only while {@link EntityBee#getLevel()} and {@link EntityBee#getSpeed()}
     * are defaults, which is the compile-time half of the claim.
     */
    private static final class BondOnlyBee implements EntityBee {

        private long bond;
        private boolean gifted;
        private V3 target;
        private V3 position;
        private V3 prevPosition;

        BondOnlyBee(long bond) {
            this.bond = bond;
        }

        @Override
        public long getBond() {
            return this.bond;
        }

        @Override
        public boolean isGifted() {
            return this.gifted;
        }

        @Override
        public V3 getTarget() {
            return this.target;
        }

        @Override
        public void setTarget(V3 target) {
            this.target = target;
        }

        @Override
        public V3 getPosition() {
            return this.position;
        }

        @Override
        public void setPosition(V3 position) {
            this.position = position;
        }

        @Override
        public V3 getPrevPosition() {
            return this.prevPosition;
        }

        @Override
        public void setPrevPosition(V3 prevPosition) {
            this.prevPosition = prevPosition;
        }

        @Override
        public void setYaw(float yaw) {
        }

        @Override
        public void setPitch(float pitch) {
        }
    }

    /**
     * Both are declared, not abstract. Asserted reflectively because the fixture above only proves
     * it by compiling: a revert to {@code abstract} would be a build failure, and a build failure
     * says nothing about which of the two was asked for.
     */
    @Test
    void theLevelAndTheSpeedAreDefaultsRatherThanAbstract() throws NoSuchMethodException {
        assertTrue(EntityBee.class.getMethod("getLevel").isDefault(),
                "EntityBee#getLevel must stay the monolith's default, or the client-side bee has "
                        + "to re-derive the curve and a second bond table appears");
        assertTrue(EntityBee.class.getMethod("getSpeed").isDefault(),
                "and so must EntityBee#getSpeed");
    }

    @Test
    void theLevelIsReadOffTheBondWithNothingElseInvolved() {
        // 0, 10, 27, 73, 197 are the first five keys of the curve, so 197 is level 5.
        assertEquals(1, new BondOnlyBee(0L).getLevel());
        assertEquals(1, new BondOnlyBee(9L).getLevel(), "floorEntry, not ceiling");
        assertEquals(2, new BondOnlyBee(10L).getLevel());
        assertEquals(5, new BondOnlyBee(197L).getLevel());
    }

    @Test
    void theSpeedFollowsTheLevelAndTheGiftingFlag() {
        BondOnlyBee fresh = new BondOnlyBee(0L);
        BondOnlyBee maxed = new BondOnlyBee(BeeUtil.BOND_PER_LEVEL.lastKey());

        assertEquals(BeeUtil.MAX_LEVEL, maxed.getLevel(), "the last threshold is the maximum level");
        assertEquals(BeeUtil.getSpeed(1, false), fresh.getSpeed(), EPSILON);
        assertEquals(BeeUtil.getSpeed(BeeUtil.MAX_LEVEL, false), maxed.getSpeed(), EPSILON);
        assertTrue(maxed.getSpeed() > fresh.getSpeed(),
                "a level is worth a step, and a step is worth travel, arrivals and honey");
        assertTrue(maxed.getSpeed() > EntityBee.DEFAULT_SPEED,
                "and never the bare default, which is the value a bee was stuck at while this was "
                        + "abstract");

        maxed.gifted = true;
        assertEquals(BeeUtil.getSpeed(BeeUtil.MAX_LEVEL, true), maxed.getSpeed(), EPSILON,
                "gifting divides by 700 instead of 900");
    }
}
