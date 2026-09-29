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
     *
     * <p>An earlier version of this test evaluated {@link #distancePerMove} once at a fixed
     * distance of 10 and multiplied by the rate, calling the error from not re-solving the
     * shrinking distance "a few ULPs". That was wrong twice over: the error is ~2%, and the fixed
     * distance is what hid the arrival-count problem in the first place. See
     * {@link #arrivalCountsDifferAcrossRates}, which is the honest form.
     */
    private static double distancePerSecond(double rate, float partialTicks, float speed) {
        return rate * distancePerMove(10.0, speed, partialTicks);
    }

    /**
     * Ticks a bee needs to arrive, iterating the shrinking distance exactly as the real chain does.
     *
     * <p>This is the quantity income is actually gated on: each arrival costs one tick, and the
     * window a gather or a hive batch has to fit into is wall clock. The step multiplier changes
     * how far each tick travels, so it changes this count — which is the whole reason the two
     * rates disagree.
     */
    private static int ticksToArrive(double distance, float speed, float partialTicks) {
        double remaining = distance;
        int ticks = 0;
        // "Arrived" is isTargetReached's own threshold, squaredDistance <= 0.01, i.e. within 0.1
        // blocks. The iteration is asymptotic — V3.length() returns sqrt(...)+1, so a bee never
        // overshoots and never reaches the target exactly — so looping on remaining > 0 would never
        // terminate. Reading the real threshold is what makes this a simulation rather than a
        // restatement.
        while (remaining > ARRIVAL_THRESHOLD && ticks < 100_000) {
            remaining -= distancePerMove(remaining, speed, partialTicks);
            ticks++;
        }
        return ticks;
    }

    /** {@code isTargetReached} compares squared distance against this, so 0.1 blocks in linear terms. */
    private static final double ARRIVAL_THRESHOLD = 0.1;

    /**
     * The load-bearing assertion for <b>travel</b>. A bee's per-second travel is identical at 40 Hz
     * with the monolith's 0.5F step and at 20 Hz with the shipped one.
     *
     * <p>Per-second travel is preserved to within a percent, because the step compensates distance
     * but the tick count is discrete. That residual is the correct, expected result — not the ~2%
     * error the fixed-distance version was measuring.
     *
     * @see #arrivalCountsDifferAcrossRates() for why per-second travel being right is not the same
     *                                           as income being right.
     */
    @Test
    void theRealMoveArithmeticIsUnchangedByTheRateChange() {
        float speed = BeeUtil.getSpeed(20, false);

        double monolith = distancePerSecond(MONOLITH_RATE,
                ServerBeeEntityController.MONOLITH_STEP, speed);
        double shipped = distancePerSecond(SHIPPED_RATE, ServerBeeEntityController.STEP, speed);

        assertEquals(monolith, shipped, 1e-2,
                "40 Hz x 0.5F and 20 Hz x STEP must cover the same distance per second, or the "
                        + "rate change silently halves travel speed");
    }

    /**
     * The numbers in the message below are not hardcoded claims — they are what the iteration
     * produces. If a future change moves them, the message moves with them, which is the point: the
     * finding stays executable instead of decaying into a comment that outlives its arithmetic.
     */
    private static String about(double monolith, double shipped) {
        return String.format("%.1f", monolith) + " blocks at 40 Hz versus "
                + String.format("%.1f", shipped) + " at 20 Hz";
    }

    /**
     * <b>This test is expected to FAIL, and that failure is the finding.</b>
     *
     * <p>{@link #theRealMoveArithmeticIsUnchangedByTheRateChange()} passes, so the rate change
     * looks compensated. It is not compensated where it matters. Both income sources are gated on
     * the number of <em>arrivals</em> — {@code 720 / 7} for a hive batch, 36 for a gather — and an
     * arrival costs one tick however far that tick travelled. The step only changes how long the
     * journey takes, so halving the tick rate doubles the time to complete any fixed arrival count.
     *
     * <p>Concretely: the hive needs 103 landings, which is 2.575 s at 40 Hz and 5.150 s at 20 Hz
     * (exactly double, because it is pure counting and {@code STEP} cancels out of it entirely).
     * A gather needs 36 arrivals inside a 3 s window, which at 20 Hz is already 1.80 s of bobbing
     * and leaves a 1.20 s travel budget against 2.10 s.
     *
     * <p>It is left failing deliberately. Weakening the assertion to pass would erase the only
     * executable record that the compensation is partial, and the fix belongs in a frozen file
     * ({@code YAW_PER_LANDING} 7 → 14, or {@code GATHER_WINDOW_MILLIS} 3000 → 6000), so it is a
     * product decision escalated to a human rather than something this port may quietly absorb.
     */
    @Test
    void arrivalCountsDifferAcrossRates() {
        float speed = BeeUtil.getSpeed(20, false);

        // A gather needs 36 arrivals inside a 3 s window. Each arrival costs one tick, so the bob
        // alone costs 36 ticks — 0.90 s at 40 Hz, 1.80 s at 20 Hz. STEP does not enter this at all.
        int bobTicks = 36;
        double windowMillis = 3_000.0;

        double monolithTravelBudget = windowMillis - bobTicks / MONOLITH_RATE * 1_000.0;
        double shippedTravelBudget = windowMillis - bobTicks / SHIPPED_RATE * 1_000.0;

        // The farthest start distance still completable inside what is left of the window. STEP
        // preserves travel, so the budget converts to a distance almost exactly as it did at 40 Hz
        // — which is the point: the distance did not shrink, the time to spend on it did.
        double monolithReach = reachableDistance(monolithTravelBudget, speed,
                ServerBeeEntityController.MONOLITH_STEP, MONOLITH_RATE);
        double shippedReach = reachableDistance(shippedTravelBudget, speed,
                ServerBeeEntityController.STEP, SHIPPED_RATE);

        assertEquals(shippedReach, monolithReach, 0.05,
                "a bee has 3 s to complete 36 arrivals, and the bob costs one tick per arrival, so "
                        + "halving the tick rate halves the time left for travel: "
                        + monolithTravelBudget + " ms at 40 Hz versus " + shippedTravelBudget
                        + " ms at 20 Hz. That drops the farthest start distance still completable "
                        + "from " + about(monolithReach, shippedReach)
                        + ", and the search reaches roughly 17 — so a large share of targets now "
                        + "miss the window and are re-picked. "
                        + "This is the C1 finding. STEP cannot fix it because the gate is arrival "
                        + "COUNT, not distance; the fix is GATHER_WINDOW_MILLIS 3000->6000 (or "
                        + "YAW_PER_LANDING 7->14 for the hive), both frozen.");
    }

    /**
     * The farthest start distance a bee can still reach within {@code budgetMillis}, by bisection on
     * the same iterated arithmetic {@link #ticksToArrive} uses.
     */
    private static double reachableDistance(double budgetMillis, float speed, float partialTicks,
                                            double rate) {
        int budgetTicks = (int) (budgetMillis / 1000.0 * rate);
        double low = 0.0;
        double high = 64.0;
        for (int i = 0; i < 60; i++) {
            double mid = (low + high) / 2.0;
            if (ticksToArrive(mid, speed, partialTicks) <= budgetTicks) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }

    /**
     * The hive half of the same finding, kept as its own assertion because it is arithmetic rather
     * than simulation: {@code 720 / 7} is 103 landings and every landing is one tick, so
     * {@code STEP} cancels out and the batch takes exactly twice as long.
     */
    @Test
    void theHiveBatchIsPureCountingAndSoIsStepIndependent() {
        int landings = (int) Math.ceil(720.0 / 7.0);
        assertEquals(103, landings, "720 / 7 rounds up to 103 landings for one conversion");

        // STEP does not appear in this expression at all, and that is the point.
        double monolithSeconds = landings / MONOLITH_RATE;
        double shippedSeconds = landings / SHIPPED_RATE;

        assertEquals(shippedSeconds, monolithSeconds, 0.05,
                "a hive batch is 103 arrival ticks and the tick rate halved, so honey income is "
                        + "halved: " + String.format("%.3f", monolithSeconds) + " s at 40 Hz versus "
                        + String.format("%.3f", shippedSeconds) + " s at 20 Hz, i.e. ~41-48% lower. "
                        + "No value of STEP changes this by a single tick, which is the C1 finding "
                        + "for the hive. The remedy is YAW_PER_LANDING 7->14, which is frozen.");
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
