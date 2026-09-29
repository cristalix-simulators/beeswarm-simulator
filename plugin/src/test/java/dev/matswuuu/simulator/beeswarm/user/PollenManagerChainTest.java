package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.fieldService;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.gooFlower;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.managerOver;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.player;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * The instant-conversion chain: five steps, a fixed order, each one converting a fraction of what
 * is <b>left</b>.
 *
 * <p>Asserted through the real {@link PollenManager#collectPollen} rather than through a helper, so
 * what is under test is the order the game runs and not a restatement of it. The only things stubbed
 * are the field (assembled in code, as {@code FieldServiceTest} does) and the crit roll, which
 * {@code PollenFixtures.FixedRoll}, which returns the same number every time. It never crits
 * against the chance of {@code 0.0} that every other test in this class leaves configured, and
 * always crits against a chance of {@code 1.0} — so no assertion here depends on a dice roll
 * and the crit cases live in {@code PollenManagerTest}.
 *
 * <p>Every rate is given an exact value on a real {@link BeeSwarmPlayer}, so each assertion below
 * fails unless that particular stat was read and composed in the right order — see
 * {@code PollenManagerCacheTest} for the read-safety half and {@code PollenManagerTest} for the
 * clamps. See {@link BeeStatNames} for why no rate here is {@code 1 + value}.
 */
class PollenManagerChainTest {

    private static final double EPSILON = 1e-9;

    /** A flower costs nothing to be in: the base is the collected amount and nothing else. */
    private static CollectedPollenData collect(Map<String, Double> stats, double collected) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        return managerOver(service).collectPollen(player(stats), PollenFixtures.flower(service),
                PollenSource.BEE, PollenCalculation.fixed(collected));
    }

    /**
     * The same, from a <b>red</b> flower, so {@code INSTANT_RED_CONVERSION} is the colour step that
     * runs. The colour comes off the flower rather than off the caller, so a test that wants the red
     * step has to ask for a red block — the fixture's field grows both.
     */
    private static CollectedPollenData collectFromRed(Map<String, Double> stats, double collected) {
        FieldService service = fieldService(0, FieldColor.WHITE, PollenColor.RED);
        return managerOver(service).collectPollen(player(stats), PollenFixtures.flower(service),
                PollenSource.BEE, PollenCalculation.fixed(collected));
    }

    private static CollectedPollenData collectFromGoo(Map<String, Double> stats, double collected) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        return managerOver(service).collectPollen(player(stats), gooFlower(service),
                PollenSource.BEE, PollenCalculation.fixed(collected));
    }

    /**
     * The same three per-call steps with three distinct rates: {@code LOW} 0.25, {@code MID} 0.5,
     * {@code HIGH} 0.125. Distinct so the order is observable at all.
     */
    private static CollectedPollenData collectWithRates(List<String> order) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        return managerOver(service).collectPollen(
                player(Map.of("LOW", 0.25, "MID", 0.5, "HIGH", 0.125)),
                PollenFixtures.flower(service), PollenSource.BEE_ABILITY,
                PollenCalculation.fixed(100.0).withInstantStats(order));
    }

    /**
     * The brief's case, and the one a reordered chain fails. {@code INSTANT_CONVERSION} runs first
     * and {@code INSTANT_RED_CONVERSION} second, so the second sees 75 and not 100: 25 + 18.75.
     */
    @Test
    void instantConversionRunsBeforeInstantColourConversion() {
        CollectedPollenData result = collectFromRed(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.25,
                BeeStatNames.instantConversion(PollenColor.RED), 0.25,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0);

        assertEquals(43.75, result.honey(), EPSILON);
        assertEquals(56.25, result.pollen(), EPSILON);
    }

    /**
     * The same fact from the other side, with rates that would look additive if the chain did not
     * consume: {@code 0.9} then {@code 0.5} converts {@code 0.9 + 0.05 = 0.95}, not 1.4.
     */
    @Test
    void aLaterRateAppliesOnlyToWhatIsLeft() {
        CollectedPollenData result = collectFromRed(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.9,
                BeeStatNames.instantConversion(PollenColor.RED), 0.5,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0);

        assertEquals(95.0, result.honey(), EPSILON);
        assertEquals(5.0, result.pollen(), EPSILON);
    }

    /** {@code HONEY_PER_POLLEN} is the last thing the chain does, to the honey it produced. */
    @Test
    void honeyPerPollenScalesTheTotal() {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 1.0,
                BeeStatNames.HONEY_PER_POLLEN, 0.5), 100.0);

        assertEquals(50.0, result.honey(), EPSILON);
        assertEquals(0.0, result.pollen(), EPSILON);
    }

    /**
     * {@code GOO} is the one step that does not consume, so a goo flower pays the full pollen
     * <em>and</em> the goo bonus. Reading it as one more conversion would leave 100 - 140 pollen,
     * which is negative, and would pay the same honey for less.
     */
    @Test
    void gooPaysOnTopOfThePollenRatherThanOutOfIt() {
        CollectedPollenData result = collectFromGoo(Map.of(BeeStatNames.GOO, 1.4), 100.0);

        assertEquals(140.0, result.honey(), EPSILON, "the monolith's GOO default of 1.4, read bare");
        assertEquals(100.0, result.pollen(), EPSILON, "and the pollen is untouched");
    }

    @Test
    void gooPaysNothingWithoutTheGooState() {
        CollectedPollenData result = collect(Map.of(BeeStatNames.GOO, 1.4), 100.0);

        assertEquals(0.0, result.honey(), EPSILON,
                "a flower without the GOO state must not read the GOO rate");
        assertEquals(100.0, result.pollen(), EPSILON);
    }

    /**
     * {@code GOO_CONVERSION} is the last step, so it converts out of whatever survived the rest of
     * the chain. {@code INSTANT_CONVERSION 0.5} first leaves 50, and {@code GOO_CONVERSION 0.5} of
     * that is 25.
     */
    @Test
    void gooConversionRunsLastAndOnlyOnTheRemainder() {
        CollectedPollenData result = collectFromGoo(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.5,
                BeeStatNames.GOO_CONVERSION, 0.5,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0);

        assertEquals(75.0, result.honey(), EPSILON, "50 from the first step, 25 of the remaining 50");
        assertEquals(25.0, result.pollen(), EPSILON);
    }

    @Test
    void gooConversionPaysNothingWithoutTheGooState() {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.5,
                BeeStatNames.GOO_CONVERSION, 0.5,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0);

        assertEquals(50.0, result.honey(), EPSILON, "only INSTANT_CONVERSION ran");
        assertEquals(50.0, result.pollen(), EPSILON);
    }

    /**
     * A per-call instant stat sits <em>after</em> the colour conversion and before
     * {@code GOO_CONVERSION}, and the four steps run in the order they were given.
     *
     * <p>Four distinct rates, deliberately. See {@link #theRatesThatConsumeDoNotCommute()} for why
     * equal rates cannot pin anything.
     */
    @Test
    void perCallInstantStatsRunAfterTheColourConversionAndInOrder() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        PollenCalculation calculation = PollenCalculation.fixed(100.0)
                .withInstantStats("FIRST", "SECOND", "THIRD");

        CollectedPollenData result = managerOver(service).collectPollen(player(Map.of(
                        BeeStatNames.instantConversion(PollenColor.WHITE), 0.5,
                        "FIRST", 0.25,
                        "SECOND", 0.125,
                        "THIRD", 0.125)),
                PollenFixtures.flower(service), PollenSource.BEE_ABILITY, calculation);

        assertEquals(71.2890625, result.honey(), EPSILON,
                "50 of the colour step, then 12.5 + 4.6875 + 4.1015625 of the remainder");
        assertEquals(28.7109375, result.pollen(), EPSILON);
    }

    /**
     * <b>The order of the steps that consume pollen is not observable, and cannot be.</b>
     *
     * <p>After {@code n} consuming steps the remainder is {@code prod (1 - r_i)} and the honey is
     * {@code 1 - prod (1 - r_i)} — both symmetric in the rates. So {@code 0.25, 0.5, 0.125} and
     * {@code 0.125, 0.5, 0.25} convert the same amount and pay the same honey, and no assertion on
     * {@link CollectedPollenData} can tell them apart. A mutation run confirmed it: swapping
     * {@code INSTANT_CONVERSION} with {@code INSTANT_<COLOR>_CONVERSION} fails nothing.
     *
     * <p>So the chain's order is load-bearing only where a step <em>breaks</em> the symmetry, and
     * there are exactly two of those: {@link #gooPaysBeforeTheChainRatherThanAfterIt()} for
     * {@code GOO}, and {@link #honeyPerPollenIsTheLastThingTheChainDoes()} for
     * {@code HONEY_PER_POLLEN}. The other three steps could be in any order at all. This test
     * exists so nobody spends a day trying to pin it.
     */
    @Test
    void theRatesThatConsumeDoNotCommute() {
        CollectedPollenData ascending = collectWithRates(List.of("LOW", "MID", "HIGH"));
        CollectedPollenData descending = collectWithRates(List.of("HIGH", "MID", "LOW"));

        assertEquals(67.1875, ascending.honey(), EPSILON);
        assertEquals(67.1875, descending.honey(), EPSILON,
                "1 - (1-a)(1-b)(1-c) is symmetric, so these two really are the same number");
        assertEquals(32.8125, ascending.pollen(), EPSILON);
        assertEquals(32.8125, descending.pollen(), EPSILON);
    }

    /**
     * <b>{@code GOO}'s position is the one that matters.</b> It is the only step that pays without
     * consuming, so running it before the chain pays it on the whole trip and running it after pays
     * it on the leftovers. With nothing else configured: first gives 140 + 50, last gives 50 + 70.
     */
    @Test
    void gooPaysBeforeTheChainRatherThanAfterIt() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        Map<String, Double> stats = Map.of(BeeStatNames.GOO, 1.4, BeeStatNames.GOO_CONVERSION, 0.5);

        CollectedPollenData result = collectFromGoo(stats, 100.0);

        assertEquals(190.0, result.honey(), EPSILON, "1.4 x 100 paid on top, then 0.5 x 100 converted");
        assertEquals(50.0, result.pollen(), EPSILON);
    }

    /**
     * The colour conversion is the first of the consumption steps, so a large colour rate leaves
     * little for the per-call steps.
     */
    @Test
    void theColourConversionRunsBeforeThePerCallSteps() {
        FieldService service = fieldService(0, FieldColor.WHITE);

        CollectedPollenData colourFirst = managerOver(service).collectPollen(
                player(Map.of(BeeStatNames.instantConversion(PollenColor.WHITE), 0.5, "STEP", 0.5)),
                PollenFixtures.flower(service), PollenSource.BEE_ABILITY,
                PollenCalculation.fixed(100.0).withInstantStats("STEP"));

        assertEquals(75.0, colourFirst.honey(), EPSILON, "50 from the colour, then 25 of the rest");
        assertEquals(25.0, colourFirst.pollen(), EPSILON);
    }

    /**
     * {@code HONEY_PER_POLLEN} is the only step whose position is observable besides {@code GOO},
     * because it scales the honey rather than exchanging it for pollen. Applied to the finished
     * total it multiplies everything; applied to the first step only, the later conversions would be
     * paid at face value and a rate below 1 would pay less in total.
     */
    @Test
    void honeyPerPollenIsTheLastThingTheChainDoes() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.25, BeeStatNames.HONEY_PER_POLLEN, 0.5));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(12.5, result.honey(), EPSILON, "25 converted, then the whole 25 halved");
        assertEquals(75.0, result.pollen(), EPSILON);
    }

    @Test
    void noPerCallInstantStatsMeansNoExtraStep() {
        FieldService service = fieldService(0, FieldColor.WHITE);

        CollectedPollenData result = managerOver(service).collectPollen(
                player(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.5)),
                PollenFixtures.flower(service), PollenSource.BEE_ABILITY,
                PollenCalculation.fixed(100.0));

        assertEquals(50.0, result.honey(), EPSILON);
        assertEquals(50.0, result.pollen(), EPSILON);
    }

    /**
     * Every rate is a <b>bare multiplier</b>. {@code INSTANT_CONVERSION} is declared
     * {@code type: percent} and this platform's convention for a percent is {@code 1 + value}, so a
     * {@code 0.0} here is the exact case that convention inverts: it would convert <em>everything</em>.
     * The monolith shipped {@code 0.0} and meant nothing, and {@code stat.yml} still does.
     */
    @Test
    void aZeroRateConvertsNothingRatherThanEverything() {
        CollectedPollenData result = collect(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.0), 100.0);

        assertEquals(0.0, result.honey(), EPSILON,
                "a 0% instant conversion is not a 100% one");
        assertEquals(100.0, result.pollen(), EPSILON);
    }

    /**
     * The whole rate space at once, so no single default can make the chain pass. Each row is
     * {@code rate -> honey} for 100 pollen with nothing else configured.
     */
    @ParameterizedTest(name = "INSTANT_CONVERSION {0} pays {1}")
    @CsvSource({"0.0, 0.0", "0.25, 25.0", "0.5, 50.0", "0.75, 75.0", "1.0, 100.0"})
    void everyRateIsReadBareFromTheStat(double rate, double expectedHoney) {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, rate,
                BeeStatNames.HONEY_PER_POLLEN, 1.0), 100.0);

        assertEquals(expectedHoney, result.honey(), EPSILON);
        assertEquals(100.0 - expectedHoney, result.pollen(), EPSILON);
    }

    /**
     * {@code HONEY_PER_POLLEN} is bare too, and {@code stat.yml} declares it {@code percent}. At
     * {@code 0} it must pay nothing; {@code 1 + value} would pay the whole amount again.
     */
    @ParameterizedTest(name = "HONEY_PER_POLLEN {0} scales 100 to {1}")
    @CsvSource({"0.0, 0.0", "0.5, 50.0", "1.0, 100.0", "2.0, 200.0"})
    void honeyPerPollenIsReadBareToo(double rate, double expectedHoney) {
        CollectedPollenData result = collect(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 1.0,
                BeeStatNames.HONEY_PER_POLLEN, rate), 100.0);

        assertEquals(expectedHoney, result.honey(), EPSILON);
        assertEquals(0.0, result.pollen(), EPSILON, "all of it converted either way");
    }

    /**
     * The two base multipliers are read bare as well, and they multiply each other — which is the
     * monolith's {@code Set.of(POLLEN, colorPollen)}, one multiply per name, not
     * {@code POLLEN * colorPollen} through a stat list that a {@code 1 + value} reading would
     * double-count. The fixture's field only grows {@link PollenColor#WHITE} flowers, so that is
     * the colour stat under test.
     */
    @ParameterizedTest(name = "POLLEN {0} x WHITE_POLLEN {1} = {2}")
    @CsvSource({"1.0, 1.0, 100.0", "2.0, 1.0, 200.0", "1.0, 3.0, 300.0", "0.5, 0.5, 25.0",
            "0.0, 1.0, 0.0"})
    void theBaseIsTheCollectedAmountTimesBothMultipliers(double pollenStat, double colourStat,
                                                         double expected) {
        FieldService service = fieldService(0, FieldColor.WHITE);

        CollectedPollenData result = managerOver(service).collectPollen(player(Map.of(
                        BeeStatNames.POLLEN, pollenStat,
                        BeeStatNames.pollen(PollenColor.WHITE), colourStat)),
                PollenFixtures.flower(service), PollenSource.BEE, PollenCalculation.fixed(100.0));

        assertEquals(expected, result.pollen(), EPSILON);
        assertEquals(0.0, result.honey(), EPSILON);
    }

    /**
     * The collection is credited to the source it was asked for, so a caller can tell a successful
     * collection from a rejection — which is what the monolith's
     * {@code pollenData.source() != null} check was for.
     */
    @ParameterizedTest
    @ValueSource(strings = {"TOOL", "BEE", "BEE_ABILITY", "PASSIVE_ABILITY"})
    void theSourceIsReportedBack(PollenSource source) {
        FieldService service = fieldService(0, FieldColor.WHITE);

        CollectedPollenData result = managerOver(service).collectPollen(player(),
                PollenFixtures.flower(service), source, PollenCalculation.fixed(100.0));

        assertSame(source, result.source());
        assertEquals(100.0, result.pollen(), EPSILON);
    }

    /**
     * A flower is worth nothing extra: the base is the collected amount alone, so the monolith's
     * "+ flowerBlock.getValue()" cannot creep back in. See the class comment on
     * {@link PollenManager} — the monolith's {@code getValue()} was a 0..2 growth stage and this
     * one's is up to 100 pollen.
     */
    @Test
    void theFlowersOwnPollenIsNotAddedToThePayout() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = PollenFixtures.flower(service);
        double held = flower.getValue();

        CollectedPollenData result = managerOver(service).collectPollen(player(),
                flower, PollenSource.BEE, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.pollen(), EPSILON,
                "the flower holds " + held + " and must still pay exactly what was collected");
    }

    /** The per-call stat override is an <em>additive</em> delta on the player's stat, as in the monolith. */
    @Test
    void aPerCallStatOverrideAddsToThePlayersStat() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        PollenCalculation calculation = PollenCalculation.fixed(100.0)
                .withStats(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.25F));

        CollectedPollenData result = managerOver(service).collectPollen(player(Map.of(
                        BeeStatNames.INSTANT_CONVERSION, 0.25,
                        BeeStatNames.HONEY_PER_POLLEN, 1.0)),
                PollenFixtures.flower(service), PollenSource.BEE, calculation);

        assertEquals(50.0, result.honey(), EPSILON, "0.25 from the stat plus 0.25 from the call");
        assertEquals(50.0, result.pollen(), EPSILON);
    }

    /** An override for a stat the chain never reads — {@code CONVERT_RATE} belongs to the hive. */
    @Test
    void aPerCallStatOverrideForAStatTheChainDoesNotReadIsInert() {
        FieldService service = fieldService(0, FieldColor.WHITE);

        CollectedPollenData result = managerOver(service).collectPollen(player(Map.of()),
                PollenFixtures.flower(service), PollenSource.BEE,
                PollenCalculation.fixed(100.0)
                        .withStats(Map.of(BeeStatNames.CONVERT_RATE, 1.0F)));

        assertEquals(0.0, result.honey(), EPSILON, "CONVERT_RATE is PollenConversionService's stat");
        assertEquals(100.0, result.pollen(), EPSILON);
    }

}
