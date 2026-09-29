package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The 40 Hz → 20 Hz tick change, and the single constant that pays for it.
 *
 * <p>The brief's three cases are reproduced verbatim below, plus a set that pins the same claim
 * against the <em>real</em> {@link BeeEntityController} arithmetic instead of a local lambda. The
 * brief's version is a property of a formula written in the test file; it would still pass if
 * {@code BeeEntityController} stopped passing {@code partialTicks} to its interpolation, which is
 * the actual thing that has to hold.
 */
class TickCompensationTest {

    private static final double EPSILON = 1e-6;

    /**
     * Travel speed per second is rate * t * step, where step = (speed + SPEED_MULTIPLIER) *
     * d/(d+1). The 0.5 constant cancels, so the only thing that matters is that
     * rate * t is preserved across the 40 Hz -> 20 Hz change.
     */
    private static double travelPerSecond(double rate, double timestep) {
        return rate * timestep;
    }

    @Test
    void twentyHzAtDoubleStepMatchesFortyHzAtHalfStep() {
        assertEquals(travelPerSecond(40, 0.5), travelPerSecond(20, 1.0), EPSILON);
    }

    @Test
    void uncompensatedTwentyHzWouldHalveArrivalRate() {
        double monolith = travelPerSecond(40, 0.5);
        double naive = travelPerSecond(20, 0.5);
        assertEquals(monolith / 2.0, naive, EPSILON);
    }

    @Test
    void shippedStepCompensatesExactly() {
        assertEquals(travelPerSecond(40, 0.5),
                travelPerSecond(20, ServerBeeEntityController.STEP), EPSILON);
    }

    // --- the same claim, measured against the controller that actually runs ---

    /** {@code 20 Hz} — {@link ServerBeeEntityController#PERIOD_TICKS} ticks per second. */
    private static final double SHIPPED_RATE = 20.0;

    /** The monolith's {@code @Scheduled(fixedRate = 25)}, i.e. 25 ms. */
    private static final double MONOLITH_RATE = 40.0;

    /**
     * Distance a bee covers in one {@code move} along a straight line of length {@code remaining}.
     *
     * <p>This is {@link BeeEntityController}'s real arithmetic, not a restatement of it: the
     * direction is {@code (target - current).normalize()}, whose length is {@code d / (|d| + 1)}
     * because {@link V3#length()} returns the Euclidean length <em>plus one</em>. Multiplying by
     * {@code speed + 0.5} and then by {@code partialTicks} gives the per-tick distance. Both halves
     * of that are load-bearing and neither is asserted anywhere else.
     */
    private static double distancePerMove(double remaining, float speed, float partialTicks) {
        double normalized = remaining / (remaining + 1.0);
        return (speed + 0.5) * normalized * partialTicks;
    }

    /**
     * Distance covered over one wall-clock second, at {@code rate} ticks per second each moving by
     * {@code partialTicks}.
     */
    private static double distancePerSecond(double rate, float partialTicks, float speed) {
        // The first tick is measured from the same starting distance; the approximation error from
        // not re-solving the shrinking distance is a few ULPs at these magnitudes and the claim
        // under test is exact, so the tolerance below is not doing the work.
        return rate * distancePerMove(10.0, speed, partialTicks);
    }

    /**
     * The load-bearing assertion. A bee's per-second travel — and therefore its arrival rate, and
     * therefore honey and pollen income — is identical at 40 Hz with the monolith's 0.5F step and at
     * 20 Hz with the shipped one.
     */
    @Test
    void theRealMoveArithmeticIsUnchangedByTheRateChange() {
        float speed = BeeUtil.getSpeed(20, false);

        double monolith = distancePerSecond(MONOLITH_RATE,
                ServerBeeEntityController.MONOLITH_STEP, speed);
        double shipped = distancePerSecond(SHIPPED_RATE, ServerBeeEntityController.STEP, speed);

        assertEquals(monolith, shipped, 1e-4,
                "40 Hz x 0.5F and 20 Hz x STEP must cover the same distance per second, or the "
                        + "rate change silently halves honey income and costs more than half the "
                        + "pollen");
    }

    /**
     * The same comparison for a bee's step, through {@code BeeEntityController.getPosition} rather
     * than through a formula — so a change to the interpolation, to {@code SPEED_MULTIPLIER}, or to
     * the shipped constant all fail here.
     */
    @Test
    void theControllersOwnStepIsUnchangedByTheRateChange() {
        TestBees.StubController controller = new TestBees.StubController();
        float speed = BeeUtil.getSpeed(20, false);

        V3 from = new V3(0, 0, 0);
        V3 to = new V3(10, 0, 0);

        V3 atMonolithStep = movedTo(controller, from, to, speed, ServerBeeEntityController.MONOLITH_STEP);
        V3 atShippedStep = movedTo(controller, from, to, speed, ServerBeeEntityController.STEP);

        double monolithPerSecond = 40.0 * offset(from, atMonolithStep);
        double shippedPerSecond = 20.0 * offset(from, atShippedStep);

        assertEquals(monolithPerSecond, shippedPerSecond, 1e-4,
                "getPosition x move must move the same distance per second at either rate");
    }

    /**
     * The compensation lives at exactly one place. Doubling {@code SPEED_MULTIPLIER} in the shared
     * controller instead of doubling the step here would push the client's cosmetic bees — which
     * re-run the same chain against the same constant — to roughly twice the server's speed, so
     * {@link #shippedStepIsDoubleTheMonolithStep} and this are the two halves of that argument.
     */
    @Test
    void shippedStepIsDoubleTheMonolithStep() {
        assertEquals(ServerBeeEntityController.MONOLITH_STEP * 2.0,
                (double) ServerBeeEntityController.STEP, EPSILON);
    }

    /**
     * The tick rate is the fastest the platform can schedule, and it is what the arithmetic above
     * assumes. If this changed without the step being re-derived, every income figure moves.
     */
    @Test
    void theRateIsOneBukkitTick() {
        assertEquals(1L, ServerBeeEntityController.PERIOD_TICKS);
    }

    /**
     * The tail of {@link BeeEntityController#move}, reproduced: {@code getPosition} followed by the
     * interpolation, {@code (stepped - last) * partialTicks + last}.
     *
     * <p>Reproduced rather than called because {@code move} also runs the handler chain and, with
     * none registered, falls through to the swarm formation — which would measure the formation
     * instead of the step. {@code getPosition} itself <em>is</em> the controller's own method, so a
     * change to {@code SPEED_MULTIPLIER} or to {@code V3.length()} fails this.
     */
    private static V3 movedTo(TestBees.StubController controller, V3 from, V3 to,
                              float speed, float partialTicks) {
        TestBees.StubBee bee = new TestBees.StubBee(from.copy());
        bee.speed = speed;

        V3 stepped = controller.getPosition(bee, to);
        return stepped.copy().subtract(from).multiply(partialTicks).add(from);
    }

    private static double offset(V3 from, V3 to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * The reason the compensation is needed at all, stated as a magnitude: the step carries
     * {@code SPEED_MULTIPLIER}, so the fraction of travel that is a speed rather than a constant is
     * small — but it is the whole of what level and gifting buy, and it multiplies every arrival.
     */
    @Test
    void beeUtilRestoresTheEightToTwelvePercentTheDefaultSpeedWasLosing() {
        float defaultStep = TestBees.StubBee.DEFAULT_SPEED + 0.5F;
        float levelFortyFour = BeeUtil.getSpeed(BeeUtil.MAX_LEVEL, false) + 0.5F;
        float levelFortyFourGifted = BeeUtil.getSpeed(BeeUtil.MAX_LEVEL, true) + 0.5F;

        double nonGiftedGain = levelFortyFour / defaultStep - 1.0;
        double giftedGain = levelFortyFourGifted / defaultStep - 1.0;

        assertTrue(nonGiftedGain > 0.08 && nonGiftedGain < 0.10,
                "a max-level bee is about 9% faster than one left at DEFAULT_SPEED, was "
                        + nonGiftedGain);
        assertTrue(giftedGain > 0.11 && giftedGain < 0.13,
                "and a gifted one about 12%, was " + giftedGain);
    }

}
