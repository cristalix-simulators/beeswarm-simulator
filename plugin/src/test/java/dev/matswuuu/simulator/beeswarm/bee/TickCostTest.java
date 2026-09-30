package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What one tick costs, and how many block lookups it makes.
 *
 * <p>Brief step 5: "the expensive part is {@code BeeGatherHandler.getTargetBlock} — up to 5
 * {@code getBlockAt} calls per <em>search</em> (the result is cached per bee afterwards). With 50
 * bees per player, measure it."
 *
 * <p><b>Nothing here reaches Bukkit.</b> {@code isPollen} is the seam the loop uses for exactly
 * this question, so counting it counts the block lookups without a chunk behind them. That also
 * keeps Mockito out of the hot path: a stubbed mock records every invocation, and a 20-player
 * measurement drives millions of them, which is enough to exhaust the 512 MB test JVM. It also makes
 * the number a <b>lower bound</b> — a real {@code getBlockAt} on a loaded chunk costs more, and
 * that is precisely the part a live server would have to measure.
 */
class TickCostTest {

    private static final int BEES_PER_PLAYER = 50;

    /**
     * A controller with a gather handler registered and running, answering {@code isPollen} from a
     * field so the block lookups can be counted and switched between the two cases the brief cares
     * about: a bee that finds a target, and one standing on barren ground.
     */
    private static final class CostController extends ServerBeeEntityController {

        int lookups = 0;
        boolean pollenEverywhere = false;

        CostController() {
            // The gather handler is what calls isPollen, so without it there is nothing to count.
            // gather() is a no-op because this measures the search, not the honey payout.
            new BeeGatherHandler(this) {
                @Override
                public void gather(UUID playerId, int beeIndex, V3 block) {
                }
            };
        }

        @Override
        public V3 getPlayerPosition(UUID playerId) {
            // A fresh V3 per call, as production does — the value is stored by setTarget.
            return new V3(0, 64, 0);
        }

        @Override
        public boolean isPollen(UUID playerId, int x, int y, int z) {
            this.lookups++;
            return this.pollenEverywhere;
        }
    }

    private static BeeSwarmPlayer playerWithBees(int bees) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(new UUID(1, 1));
        for (int b = 0; b < bees; b++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 44, 1_000L));
        }
        return player;
    }

    /**
     * A bee's first search is a walk down at most five blocks below the player, so it costs 1 to 5
     * lookups. This is the per-search figure the brief quotes.
     */
    @Test
    void aBeesFirstSearchCostsAtMostFiveLookups() {
        CostController controller = new CostController();
        controller.pollenEverywhere = true;

        controller.tick(playerWithBees(BEES_PER_PLAYER));

        int perBee = controller.lookups / BEES_PER_PLAYER;
        assertTrue(perBee >= 1 && perBee <= 5,
                "getTargetBlock walks down at most five blocks below the player, so a bee's first "
                        + "search costs 1 to 5 lookups, was " + perBee + " for " + BEES_PER_PLAYER
                        + " bees (" + controller.lookups + " total)");
    }

    /**
     * The brief's "cached per bee afterwards", and the reason a busy hive is affordable: a bee that
     * <b>has</b> a target flies to it without searching again, so the cost is bounded by the
     * 3-second gather window rather than by the tick count.
     */
    @Test
    void aBeeThatHasATargetDoesNotSearchAgain() {
        CostController controller = new CostController();
        controller.pollenEverywhere = true;
        BeeSwarmPlayer player = playerWithBees(BEES_PER_PLAYER);

        controller.tick(player);
        int afterFirst = controller.lookups;

        for (int tick = 0; tick < 20; tick++) {
            controller.tick(player);
        }

        assertEquals(0, controller.lookups - afterFirst,
                "a bee with a target flies to it without another lookup. The first pass cost "
                        + afterFirst + " lookups for " + BEES_PER_PLAYER + " bees.");
    }

    /**
     * <b>The expensive case, and the one the brief's concern actually turns on.</b>
     *
     * <p>A bee that finds <em>nothing</em> is not cached. {@code BeeGatherHandler.getData} only
     * stores a target when the search succeeds, so on barren ground the search repeats on the very
     * next tick — 5 lookups per bee per tick, indefinitely, rather than 5 per window.
     *
     * <p>This is the monolith's behaviour verbatim ({@code getData} has the same shape there) and
     * it is the number that decides whether a player standing in an empty field is cheap or
     * expensive. It is asserted rather than left as a comment because the difference between 5
     * lookups per bee per window and 5 per bee per tick is a factor of the tick count per window:
     * 120 at the shipped 6 s window and 20 Hz. (It was 60 before the window was doubled in fix
     * round 2, which made this figure worse, not better.)
     */
    @Test
    void aBeeThatFindsNothingReSearchesEveryTick() {
        CostController controller = new CostController();
        controller.pollenEverywhere = false;
        BeeSwarmPlayer player = playerWithBees(BEES_PER_PLAYER);

        controller.tick(player);
        int afterFirst = controller.lookups;

        for (int tick = 0; tick < 20; tick++) {
            controller.tick(player);
        }
        int afterTwentyMore = controller.lookups - afterFirst;

        int perTickPerBee = afterTwentyMore / 20 / BEES_PER_PLAYER;
        assertTrue(perTickPerBee >= 1 && perTickPerBee <= 5,
                "a failed search is not cached, so a bee on barren ground re-searches every tick: "
                        + perTickPerBee + " lookups per bee per tick. First pass cost " + afterFirst
                        + " for " + BEES_PER_PLAYER + " bees.");
    }

    /**
     * The arithmetic cost, at a scale that stands in for a live server: 20 players x 50 bees, 400
     * ticks, which is 20 simulated seconds at 20 Hz and 400 000 bee-steps.
     *
     * <p>Deliberately modest. The block lookups are counted exactly by the tests above, and the
     * arithmetic is the cheap half; a larger number here would only make the suite slower without
     * saying anything the counts do not.
     */
    @Test
    void theArithmeticCostOfATickIsAFractionOfTheBudget() {
        int players = 20;
        int ticks = 400;
        CostController controller = new CostController();
        controller.pollenEverywhere = true;
        BeeSwarmPlayer[] roster = new BeeSwarmPlayer[players];
        for (int p = 0; p < players; p++) {
            roster[p] = playerWithBees(BEES_PER_PLAYER);
        }

        // A few untimed passes, so the JIT has compiled the chain before anything is measured.
        for (int warmup = 0; warmup < 20; warmup++) {
            for (BeeSwarmPlayer player : roster) {
                controller.tick(player);
            }
        }

        long start = System.nanoTime();
        for (int tick = 0; tick < ticks; tick++) {
            for (BeeSwarmPlayer player : roster) {
                controller.tick(player);
            }
        }
        long elapsedNanos = System.nanoTime() - start;

        double millisPerTick = elapsedNanos / 1_000_000.0 / ticks;
        double microsPerBeeStep = elapsedNanos / 1_000.0
                / (ticks * (double) players * BEES_PER_PLAYER);

        System.out.printf("""
                        [tick cost] %d players x %d bees, %d ticks (%.0f simulated seconds at 20 Hz)
                          total          : %.1f ms
                          per tick       : %.4f ms   (Bukkit budget is 50 ms)
                          per bee step   : %.3f us
                          budget used    : %.4f%%
                        %n""",
                players, BEES_PER_PLAYER, ticks, ticks * 0.05,
                elapsedNanos / 1_000_000.0,
                millisPerTick,
                microsPerBeeStep,
                millisPerTick / 50.0 * 100.0);

        assertTrue(millisPerTick < 50.0,
                "a tick must fit in the 50 ms Bukkit budget, was " + millisPerTick + " ms");
    }

    /**
     * The same loop with the barren-ground case, because that is the one that searches every tick.
     * The difference between this and the test above is the entire per-tick block-lookup cost.
     */
    @Test
    void theBarrenGroundCaseIsTheExpensiveOne() {
        int players = 20;
        int ticks = 400;
        BeeSwarmPlayer[] roster = new BeeSwarmPlayer[players];
        CostController barren = new CostController();
        barren.pollenEverywhere = false;
        for (int p = 0; p < players; p++) {
            roster[p] = playerWithBees(BEES_PER_PLAYER);
        }

        for (int warmup = 0; warmup < 20; warmup++) {
            for (BeeSwarmPlayer player : roster) {
                barren.tick(player);
            }
        }
        barren.lookups = 0;

        long start = System.nanoTime();
        for (int tick = 0; tick < ticks; tick++) {
            for (BeeSwarmPlayer player : roster) {
                barren.tick(player);
            }
        }
        long elapsedNanos = System.nanoTime() - start;

        double millisPerTick = elapsedNanos / 1_000_000.0 / ticks;
        double lookupsPerTick = barren.lookups / (double) ticks;
        double lookupsPerBee = lookupsPerTick / (players * BEES_PER_PLAYER);

        System.out.printf("""
                        [tick cost, barren ground] %d players x %d bees, %d ticks
                          per tick       : %.4f ms   (Bukkit budget is 50 ms)
                          lookups / tick : %.0f  (%.1f per bee, every tick)
                          budget used    : %.4f%%
                        %n""",
                players, BEES_PER_PLAYER, ticks,
                millisPerTick,
                lookupsPerTick,
                lookupsPerBee,
                millisPerTick / 50.0 * 100.0);

        assertTrue(millisPerTick < 50.0,
                "even the every-tick-search case must fit the 50 ms budget, was "
                        + millisPerTick + " ms with " + lookupsPerTick + " lookups per tick");
    }


    /**
     * The cost of the handler Wave 3 adds, measured rather than estimated.
     *
     * <p>This is the one test in the class that is about a handler <b>production does not
     * register</b>. {@code ServerBeeAbilityHandler} needs Wave 3's {@code TokenService}, so nothing
     * constructs it — see {@code BeeAbilityHandler}'s class comment — and the shipped chain is two
     * handlers long. That is the right answer today, but "an extra handler per bee per tick at
     * 20 Hz" is a number a reviewer should see rather than trust, so this measures it.
     *
     * <p>The same 20 players x 50 bees x 400 ticks as
     * {@link #theArithmeticCostOfATickIsAFractionOfTheBudget()}, with one extra handler registered
     * between Hive and Gather. The ability handler here is the cheapest shape it can have: a
     * {@code getToken} that immediately returns {@code null}. That is deliberate and it is the
     * <b>upper bound on the saving</b>, not a lower bound on the cost — the real handler's
     * {@code getToken} resolves a player, reads a Bukkit {@code Player}, possibly rescans the blocks
     * around them and draws an ability, which is where the real cost lives and which is Wave 3's to
     * measure. What this shows is the floor: one extra virtual call, one map lookup and one
     * null-check per bee per tick, against the block-lookup cost the two shipped handlers already
     * pay.
     *
     * <p>Nothing here is Bukkit and no assertion on wall-clock time is tight; the assertion is that
     * the extra handler is a small fraction of the tick, with a generous factor so the test is not
     * flaky on a loaded CI machine.
     */
    @Test
    void aThirdHandlerCostsAFractionOfATick() {
        int players = 20;
        int ticks = 400;

        // Each configuration measured twice, in both orders, and the MINIMUM of each pair kept. The
        // per-handler cost here is a fraction of a microsecond against a chain that takes well under
        // a millisecond, so a single sample of each would be dominated by JIT and GC noise and the
        // delta could easily come out negative or 50%. Two orders, best-of-two, is the cheapest
        // thing that is not a lie.
        double without = Math.min(measure(players, ticks, false), measure(players, ticks, false));
        double with = Math.min(measure(players, ticks, true), measure(players, ticks, true));

        double microsPerBeeStep = (with - without) / 1_000.0 / (ticks * (double) players * BEES_PER_PLAYER);
        System.out.printf("""
                        [tick cost, third handler] %d players x %d bees, %d ticks
                          without it   : %.4f ms/tick
                          with it      : %.4f ms/tick
                          difference   : %.4f ms/tick  (%.4f%% of the 50 ms Bukkit budget)
                          per bee step : %.4f us
                        %n""",
                players, BEES_PER_PLAYER, ticks, without, with, with - without,
                (with - without) / 50.0 * 100.0, microsPerBeeStep);

        assertTrue(with < 50.0,
                "a tick must fit in the 50 ms Bukkit budget with the extra handler too, was "
                        + with + " ms");
        // The load-bearing bound. 1000 bee-steps at 20 Hz with an extra handler is 1000 extra
        // calls a tick, and this says that is still well under a millisecond - 2% of the budget -
        // so the decision NOT to register it yet is about correctness (no token to collect), never
        // about affordability. If this ever fails, the answer is not to raise the number.
        assertTrue(with - without < 1.0,
                "the third handler added " + (with - without) + " ms per tick for " + players
                        + " players x " + BEES_PER_PLAYER + " bees, which is over 1 ms and 2% of "
                        + "the Bukkit budget on its own");
    }

    /** One timed pass over {@code players x BEES_PER_PLAYER} bees, with or without the handler. */
    private static double measure(int players, int ticks, boolean withAbilityHandler) {
        CostController controller = new CostController();
        controller.pollenEverywhere = true;
        if (withAbilityHandler) {
            TestBees.newDecliningAbilityHandler(controller);
        }
        BeeSwarmPlayer[] roster = new BeeSwarmPlayer[players];
        for (int p = 0; p < players; p++) {
            roster[p] = playerWithBees(BEES_PER_PLAYER);
        }
        for (int warmup = 0; warmup < 20; warmup++) {
            for (BeeSwarmPlayer player : roster) {
                controller.tick(player);
            }
        }
        long start = System.nanoTime();
        for (int tick = 0; tick < ticks; tick++) {
            for (BeeSwarmPlayer player : roster) {
                controller.tick(player);
            }
        }
        // The parentheses matter: `System.nanoTime() - start / 1_000_000.0` would divide the epoch
        // reading by a million and subtract, which is a number near 1e14 and not a duration.
        return (System.nanoTime() - start) / 1_000_000.0 / ticks;
    }
}