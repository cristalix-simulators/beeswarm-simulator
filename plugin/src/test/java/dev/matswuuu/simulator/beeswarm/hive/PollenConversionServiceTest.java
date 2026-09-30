package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;

/**
 * The pollen to honey economy. See {@link PollenConversionService} for why {@code CONVERT_RATE} is
 * read bare as a multiplier rather than as the {@code 1 + value} bonus this platform's {@code percent}
 * convention would otherwise suggest.
 *
 * <p>Every test runs against a real {@link BeeSwarmPlayer} with real {@link FlatStat} /
 * {@link PercentStat} registrations rather than a {@code StatHolder} stub, because the cache in
 * {@code SimulatorPlayer.getStatValue} is exactly what one of these tests is about. None of them
 * reads {@code stat.yml}: the stats are the test's own, so these cases pin the arithmetic and are
 * unaffected by whatever default a config file ships.
 */
class PollenConversionServiceTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(7, 7);
    private static final V3 PLAYER_POSITION = new V3(0, 0, 0);

    private final TestBees.StubController controller = new TestBees.StubController();
    private final List<UUID> stopped = new ArrayList<>();
    private final BeeHiveHandler hive = new RecordingHiveHandler(controller, stopped);
    // withBalance(0.0), not a bare player: honey is a GameResource since the shop landed, and a
    // player holding none reads zero from getHoney() and takes nothing from setHoney(). Every
    // honey assertion below is about PollenConversionService, so the store has to be there for
    // the test to be about anything.
    private final BeeSwarmPlayer player =
            BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
    private final PollenConversionService service =
            new PollenConversionService(controller, TestBridges.recording());

    @Test
    void convertsAWholeProductionAtARateOfOne() {
        given(1000.0, 1.0, 2.0);

        assertEquals(20.0, service.convert(player, 10.0), EPSILON,
                "10 pollen of production at rate 1 pays at 2 honey per pollen");
        assertEquals(990.0, player.getPollen(), EPSILON);
        assertEquals(20.0, player.getHoney(), EPSILON);
    }

    /**
     * The load-bearing test, and the one a hardcoded rate fails. Five rates, each asserted against
     * the honey the run actually produced, so the expected value is the test's own rate and the only
     * way to produce it is to have read that rate out of the player's stat cache.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.25, 0.5, 1.0, 4.0})
    void theRateIsReadFromTheStatAndNothingElse(double rate) {
        given(1000.0, rate, 1.0);

        double honey = service.convert(player, 10.0);

        assertEquals(10.0 * rate, honey, EPSILON, "honey is the production scaled by the stat");
        assertEquals(1000.0 - 10.0 * rate, player.getPollen(), EPSILON,
                "and the same pollen leaves the bank");
    }

    @Test
    void honeyPerPollenIsAlsoReadFromTheStat() {
        given(1000.0, 1.0, 0.5);

        assertEquals(5.0, service.convert(player, 10.0), EPSILON);
    }

    @Test
    void capsAtThePollenInTheBankSoAConversionCannotOverdraw() {
        given(3.0, 1.0, 1.0);

        assertEquals(3.0, service.convert(player, 10.0), EPSILON,
                "only the 3 pollen in the bank can convert");
        assertEquals(0.0, player.getPollen(), EPSILON);
    }

    /**
     * A rate of zero pays nothing — the monolith's {@code instantConvert(user, 0, bypass = false)}
     * returned early — and, just as importantly, does not stop the hive. Pollen is still in the bank,
     * so the bees keep orbiting and pay out as soon as the stat comes back. This is a stat zeroed by
     * an aura or a booster, not the default: {@code stat.yml} ships the monolith's {@code 1}.
     */
    @Test
    void aRateOfZeroPaysNothingAndLeavesTheHiveRunning() {
        given(1000.0, 0.0, 1.0);
        hive.setConverting(PLAYER_ID, true);

        assertEquals(0.0, service.convert(player, 10.0), EPSILON);
        assertEquals(1000.0, player.getPollen(), EPSILON, "nothing was taken either");
        assertEquals(List.of(), stopped, "a hive that is not paid for is not stopped");
        assertTrue(claimsTargets());
    }

    /**
     * A negative rate is floored at zero rather than banking a debt — the monolith's
     * {@code CalculationUtil.calculate} ended with {@code Math.max(0, value)}.
     */
    @Test
    void aNegativeRateIsFlooredAtZero() {
        given(1000.0, -5.0, 1.0);

        assertEquals(0.0, service.convert(player, 10.0), EPSILON);
        assertEquals(1000.0, player.getPollen(), EPSILON, "a negative rate never removes pollen");
    }

    @Test
    void runningTheHiveDryStopsIt() {
        given(10.0, 1.0, 1.0);
        hive.setConverting(PLAYER_ID, true);

        service.convert(player, 10.0);

        assertEquals(0.0, player.getPollen(), EPSILON);
        assertEquals(List.of(PLAYER_ID), stopped, "the hive stops itself once the bank is empty");
        assertFalse(claimsTargets(), "and the chain no longer claims the bee");
    }

    /**
     * The remainder is snapped to zero rather than banked, and the stop is driven by the leftover —
     * not only by an exact drain. A rate of 0.2 over a production of 10 converts 2 of the 2.5, which
     * leaves 0.5: under {@link PollenConversionService#MINIMUM_POLLEN}, so it is cleared and the
     * hive stops.
     */
    @Test
    void aFractionalRemainderStopsTheHiveAndIsSnappedToZero() {
        given(2.5, 0.2, 1.0);
        hive.setConverting(PLAYER_ID, true);

        assertEquals(2.0, service.convert(player, 10.0), EPSILON);
        assertEquals(0.0, player.getPollen(), EPSILON, "0.5 is below the minimum and is not banked");
        assertEquals(List.of(PLAYER_ID), stopped);
    }

    /**
     * {@code SimulatorPlayer.getStatValue} hands back the <em>cached</em> {@code BigNumber}, not a
     * copy, and {@code BigNumber}'s arithmetic mutates its receiver. A read followed by an in-place
     * multiply would corrupt the player's stat cache for the rest of the session and for every later
     * read of that name. This pins that the cache is untouched and that two conversions at the same
     * rate pay the same amount.
     */
    @Test
    void readingTheRateDoesNotCorruptTheStatCache() {
        given(1000.0, 0.5, 1.0);

        double first = service.convert(player, 10.0);
        assertEquals(0.5, player.getStatValue(BeeStatNames.CONVERT_RATE).toDouble(), EPSILON,
                "reading CONVERT_RATE mutated the player's stat cache");
        assertEquals(1.0, player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).toDouble(), EPSILON);

        double second = service.convert(player, 10.0);

        // 0.5 of a production of 10 is 5 pollen, so two batches drain 10 of the 1000 banked.
        assertEquals(first, second, EPSILON, "the second batch pays what the first one did");
        assertEquals(990.0, player.getPollen(), EPSILON);
    }

    /**
     * A missing {@link BeeHiveHandler} costs a log line and nothing else.
     *
     * <p>This used to throw. {@code SafeScheduler.guard} catches {@code Throwable}, so the throw
     * never reached the log as a failure of the tick — it aborted the <em>rest</em> of it, skipping
     * every other bee and every other player, and leaving {@code BeeHiveHandler.handle} short of
     * {@code setMovingTowardsPlayer(true)} so the paying bee's spin state was half-updated. A wiring
     * bug must not be able to do that, so the service logs and returns.
     *
     * <p>The assertion that matters is the return value: {@code convert} handing back the honey it
     * paid is what proves control returned to the caller, which is the whole difference between a
     * warned-about tick and an aborted one.
     */
    @Test
    void aMissingHiveHandlerWarnsRatherThanAbortingTheCallersTick() {
        BeeSwarmPlayer lonely = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        lonely.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        lonely.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        lonely.setPollen(0.5);

        PollenConversionService unwired = new PollenConversionService(
                new TestBees.StubController(), TestBridges.recording());

        double honey = assertDoesNotThrow(() -> unwired.convert(lonely, 1.0),
                "a wiring bug must not abort the tick it happens on");

        assertEquals(0.5, honey, EPSILON, "the conversion still paid; only the stop was skipped");
        assertEquals(0.0, lonely.getPollen(), EPSILON, "and the unusable remainder is still cleared");
    }

    /** Registers the two stats conversion reads, at the given values, and banks the pollen. */
    private void given(double pollen, double convertRate, double honeyPerPollen) {
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, convertRate));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, honeyPerPollen));
        player.setPollen(pollen);
    }

    /** Whether the chain would still claim this player's bee, i.e. the hive is still converting. */
    private boolean claimsTargets() {
        return hive.handle(PLAYER_ID, 0, beeAt(PLAYER_POSITION)) != null;
    }

    private static EntityBee beeAt(V3 where) {
        var bee = new TestBees.StubBee(where.copy());
        bee.setTarget(where.copy());
        return bee;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /**
     * A {@link BeeHiveHandler} that records every stop. The chain's own converting map is private, so
     * this is the only way to observe the stop without depending on that; {@link #claimsTargets}
     * covers the same thing the other way, from the outside.
     */
    private static final class RecordingHiveHandler extends BeeHiveHandler {

        private final List<UUID> stopped;

        private RecordingHiveHandler(TestBees.StubController controller, List<UUID> stopped) {
            super(controller);
            this.stopped = stopped;
        }

        @Override
        public V3 getHiveSlotPosition(int beeIndex) {
            return PLAYER_POSITION;
        }

        @Override
        public void makeHoney(UUID playerId, int beeIndex) {
        }

        @Override
        public void setConverting(UUID playerId, boolean converting) {
            super.setConverting(playerId, converting);
            if (!converting) {
                stopped.add(playerId);
            }
        }

    }

}
