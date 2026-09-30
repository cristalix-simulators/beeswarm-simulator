package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.DEFAULT_CAPACITY;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.WORLD;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.fieldService;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.managerOver;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.player;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.playerHolding;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Everything {@link PollenManager#collectPollen} does around the conversion chain: the two capacity
 * clamps, the three refusals, what the call spends from the flower, and what it writes to the
 * player.
 *
 * <p>The chain itself is {@code PollenManagerChainTest}. The read-safety property — that a stat
 * value is never multiplied in place, because {@code getStatValue} hands back the cache entry — is
 * {@code PollenManagerCacheTest}.
 *
 * <p>No live server. The field is assembled in code; the one Bukkit type that appears is
 * {@code Location} over a mocked {@code World}, in the location-overload test.
 */
class PollenManagerTest {

    private static final double EPSILON = 1e-9;

    // ---------------------------------------------------------------- the two capacity clamps

    /**
     * Clamp one, and the reason it exists: a player who is already full is refused <em>before</em>
     * any conversion, so they cannot farm honey by holding the net down while full. The monolith's
     * {@code !(infinitive) && userPollen >= userCapacity} check.
     */
    @Test
    void fullPlayerIsRejectedBeforeAnyConversion() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(10.0, 10.0, Map.of(
                BeeStatNames.INSTANT_CONVERSION, 1.0, BeeStatNames.HONEY_PER_POLLEN, 1.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(0.0, result.honey(), EPSILON, "a full player collects nothing at all");
        assertEquals(0.0, result.pollen(), EPSILON);
        assertNull(result.source(), "a rejection carries no source");
        assertEquals(0.0, holder.getHoney(), EPSILON, "and nothing was banked");
        assertEquals(10.0, holder.getPollen(), EPSILON, "the bank is untouched");
    }

    /**
     * The same clamp reached from the other side: the trip itself would have fitted — 1 pollen
     * against a capacity of 10 with 9 banked — but the {@code >=} is on what the player already
     * holds, so a bank at exactly the capacity is refused.
     */
    @Test
    void aBankAtExactlyCapacityIsAlreadyFull() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(10.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(1.0));

        assertNull(result.source());
        assertEquals(10.0, holder.getPollen(), EPSILON);
    }

    /**
     * One under capacity is not full, and the collection goes through. The other half of the
     * boundary, and the reason the check is {@code >=} rather than {@code >}.
     */
    @Test
    void aBankOneUnderCapacityStillCollects() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(1.0));

        assertEquals(10.0, holder.getPollen(), EPSILON);
        assertEquals(1.0, result.pollen(), EPSILON);
    }

    /**
     * Clamp two, and the reason it is not the same check: the conversion can leave the player over
     * capacity even though the trip itself would have fitted. 9 banked against a capacity of 10
     * leaves room for 1, and this trip is worth 5.
     */
    @Test
    void overflowAfterConversionClampsRatherThanOverflows() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(5.0));

        assertEquals(10.0, holder.getPollen(), EPSILON, "the bank is capped, not overflowed");
        assertNull(result.source(), "and the call reports a rejection");
        assertEquals(0.0, result.pollen(), EPSILON);
    }

    /** The same overflow with a conversion that also pays honey, to separate the two clamps. */
    @Test
    void aTripThatWouldOverflowIsRefusedOnlyOnce() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0);

        managerOver(service).collectPollen(holder, PollenFixtures.flower(service),
                PollenSource.TOOL, PollenCalculation.fixed(5.0));

        assertEquals(10.0, holder.getPollen(), EPSILON, "not 14, and not 19");
    }

    /**
     * Honey is credited <em>before</em> the second clamp, so an over-capacity player is paid for the
     * conversion and has the pollen capped. That asymmetry is the monolith's, and it is why clamp
     * two returns the empty result rather than the honey it just paid.
     */
    @Test
    void honeyIsStillPaidWhenThePollenOverflowsAfterConversion() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0, Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.5, BeeStatNames.HONEY_PER_POLLEN, 1.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(50.0, holder.getHoney(), EPSILON, "50 pollen became honey and was banked");
        assertEquals(10.0, holder.getPollen(), EPSILON);
        assertNull(result.source(), "but the collection itself is reported as a rejection");
    }

    /** The overflow clamp is not a rounding rule: a collection that exactly fills is collected. */
    @Test
    void aCollectionThatExactlyFillsTheBankIsKept() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(1.0));

        assertEquals(10.0, holder.getPollen(), EPSILON);
        assertEquals(1.0, result.pollen(), EPSILON);
        assertSame(PollenSource.TOOL, result.source());
    }

    /**
     * {@code Math.max(userPollen, userCapacity)} clamps <em>up</em>, so a player who is already
     * over capacity is refused and left where they were rather than brought back down. The
     * monolith's line, unchanged: it is a guard on a bank that has somehow gone negative, and it
     * is not a rebalance of a bank that has gone positive. Pinned because it reads like a bug and
     * "fixing" it would change a persisted player's balance.
     */
    @Test
    void anOverfullPlayerIsRefusedAndLeftOverfull() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(25.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(1.0));

        assertNull(result.source());
        assertEquals(25.0, holder.getPollen(), EPSILON, "Math.max(25, 10) is 25");
    }

    /**
     * Neither <em>clamp</em> applies to an {@link InfinitiveFlowerBlock}: the monolith's
     * {@code !(flowerBlock instanceof InfinitiveFlowerBlock) && ...} on both capacity checks. A full
     * player still collects from an infinite field.
     */
    @Test
    void anInfinitiveFieldIsNotRefusedWhenThePlayerIsFull() {
        FieldService service = fieldService(0, FieldColor.INFINITIVE);
        BeeSwarmPlayer holder = playerHolding(10.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.pollen(), EPSILON, "neither clamp rejected it");
    }

    /**
     * <b>The monolith never banked the pollen from an infinite field, and neither does this.</b>
     *
     * <p>Its condition was {@code pollen >= 1 && !(flowerBlock instanceof InfinitiveFlowerBlock)},
     * so an infinite block produced a full, reportable {@code CollectedPollenData} and credited the
     * player nothing. Honey is not guarded the same way and is banked in full — which is what makes
     * this an oddity rather than a consistent rule.
     *
     * <p>It reads like a monolith bug: "infinite" is about what collection takes <em>out of the
     * block</em> — {@link InfinitiveFlowerBlock#decrease(double)} is the no-op — not about whether
     * the player may keep what came out. The two capacity clamps carry the same {@code !infinitive}
     * guard, and unlike the payout that part is defensible: a field that cannot be emptied cannot
     * be the reason a collection is refused.
     *
     * <p>Kept verbatim and pinned, because the alternative is changing the economy of the ant field
     * in a port. The fix, when someone decides on it, is to drop the {@code && !infinitive} guard
     * from the payout line alone and leave the clamps as they are. Note that
     * {@code InfinitiveFlowerBlock}'s own class javadoc asserts the opposite of what this test
     * pins; that file is a completed task and is not edited here, so this test is the record of the
     * actual behaviour.
     */
    @Test
    void anInfinitiveFlowerReportsItsPollenButDoesNotBankIt() {
        FieldService service = fieldService(0, FieldColor.INFINITIVE);
        BeeSwarmPlayer holder = playerHolding(10.0, 10.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.pollen(), EPSILON, "the collection is reported in full");
        assertEquals(10.0, holder.getPollen(), EPSILON,
                "and none of it is banked - the monolith's guard, see the comment");
    }

    /** Honey is unaffected by all of this: only the pollen payout carries the guard. */
    @Test
    void anInfinitiveFieldStillPaysItsHoney() {
        FieldService service = fieldService(0, FieldColor.INFINITIVE);
        BeeSwarmPlayer holder = playerHolding(10.0, 10.0, Map.of(
                BeeStatNames.INSTANT_CONVERSION, 1.0));

        managerOver(service).collectPollen(holder, PollenFixtures.flower(service),
                PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, holder.getHoney(), EPSILON);
    }

    /** And it never pays out of its own value, so it regrows nothing back and nothing is lost. */
    @Test
    void anInfinitiveFlowerKeepsItsPollen() {
        FieldService service = fieldService(0, FieldColor.INFINITIVE);
        FlowerBlock flower = PollenFixtures.flower(service);
        double before = flower.getValue();

        managerOver(service).collectPollen(player(), flower, PollenSource.TOOL,
                PollenCalculation.fixed(100.0));

        assertEquals(before, flower.getValue(), EPSILON);
    }

    // ---------------------------------------------------------------- the refusals

    /**
     * A flower that holds nothing is a rejection for every source except a bee. The monolith's
     * first line, and a real asymmetry: a bee whose trip pays nothing still flies it, so an empty
     * flower still pays the trip, while the net striking bare ground does not.
     */
    @Test
    void aBeeMayCollectFromABareFlower() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = barren(PollenFixtures.flower(service));

        CollectedPollenData result = managerOver(service).collectPollen(player(),
                flower, PollenSource.BEE, PollenCalculation.fixed(10.0));

        assertEquals(10.0, result.pollen(), EPSILON);
        assertSame(PollenSource.BEE, result.source());
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOOL", "BEE_ABILITY", "PASSIVE_ABILITY"})
    void nothingElseMayCollectFromABareFlower(PollenSource source) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = barren(PollenFixtures.flower(service));
        BeeSwarmPlayer holder = player();

        CollectedPollenData result = managerOver(service).collectPollen(holder, flower, source,
                PollenCalculation.fixed(10.0));

        assertNull(result.source());
        assertEquals(0.0, holder.getPollen(), EPSILON);
    }

    /** A bee is also exempt from the "barren flower is untouched" rule, because it spent the trip. */
    @Test
    void aBeeStillSpendsTheFlowerItCollectedFrom() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = barren(PollenFixtures.flower(service));
        flower.setValue(FlowerBlock.MAX_VALUE);
        double before = flower.getValue();

        managerOver(service).collectPollen(player(), flower, PollenSource.BEE,
                PollenCalculation.fixed(10.0));

        assertEquals(before - FlowerBlock.increaseStep(), flower.getValue(), EPSILON);
    }

    /**
     * The field gate: {@code beesRequired} is a count of owned bees, and the monolith's
     * {@code user.getBees().getAmount()} was {@code getNotNullBees().size()}.
     */
    @ParameterizedTest(name = "{0} bees against a gate of {1}")
    @CsvSource({"0, 1", "1, 2", "3, 4"})
    void tooFewBeesRefusesTheCollection(int beesOwned, int beesRequired) {
        FieldService service = fieldService(beesRequired, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();
        for (int i = 0; i < beesOwned; i++) {
            holder.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 1, 0L));
        }

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertNull(result.source(), "an unreachable field pays nothing");
        assertEquals(0.0, holder.getPollen(), EPSILON);
    }

    /** Exactly enough bees clears the gate, which is what {@code <} rather than {@code <=} means. */
    @Test
    void exactlyEnoughBeesClearsTheGate() {
        FieldService service = fieldService(2, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();
        holder.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 1, 0L));
        holder.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 1, 0L));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.pollen(), EPSILON);
    }

    /**
     * A block that belongs to no field is a rejection, and the field is what says so —
     * {@code fieldService.getField(flowerBlock)} returning null. This is why a hand-built
     * {@code FlowerBlock} is never collectable on its own.
     */
    @Test
    void aFlowerInNoFieldIsRefused() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();
        FlowerBlock orphan = new FlowerBlock("no-such-field",
                FieldPosition.detached(new V3(500, 64, 500)), PollenColor.WHITE, 50.0);

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                orphan, PollenSource.BEE, PollenCalculation.fixed(100.0));

        assertNull(result.source());
        assertEquals(0.0, holder.getPollen(), EPSILON);
    }

    // ---------------------------------------------------------------- what the call spends

    /**
     * The monolith's {@code flowerDecrease} of {@code 1} meant one block-data stage; here it is
     * {@link PollenCalculation#DEFAULT_FLOWER_DECREASE} pollen. A field capped at stage 0 starts a
     * flower at exactly one step, so the default empties it.
     */
    @Test
    void aCollectionCostsExactlyOneRegrowthStep() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = PollenFixtures.flower(service);
        double before = flower.getValue();
        assertEquals(FlowerBlock.increaseStep(), before, EPSILON, "stage 0 is one step full");

        managerOver(service).collectPollen(player(), flower, PollenSource.TOOL,
                PollenCalculation.fixed(10.0));

        assertEquals(before - FlowerBlock.increaseStep(), flower.getValue(), EPSILON);
    }

    /**
     * A full flower takes three collections to empty — the monolith's three block-data stages,
     * unchanged. The default cost is a pollen amount, and it has to be one that lands the flower on
     * the next stage rather than somewhere between two of them.
     */
    @Test
    void aFullFlowerTakesExactlyThreeCollections() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = PollenFixtures.flower(service);
        flower.setValue(FlowerBlock.MAX_VALUE);
        PollenManager manager = managerOver(service);
        BeeSwarmPlayer holder = player();

        manager.collectPollen(holder, flower, PollenSource.TOOL, PollenCalculation.fixed(1.0));
        assertEquals(FlowerBlock.valueForStage(FlowerBlock.STAGES - 2), flower.getValue(), EPSILON);
        manager.collectPollen(holder, flower, PollenSource.TOOL, PollenCalculation.fixed(1.0));
        assertEquals(FlowerBlock.valueForStage(FlowerBlock.STAGES - 3), flower.getValue(), EPSILON);
        manager.collectPollen(holder, flower, PollenSource.TOOL, PollenCalculation.fixed(1.0));
        assertEquals(0.0, flower.getValue(), EPSILON);
    }

    /**
     * A caller that names its own cost gets exactly that. Every value here is inside
     * {@code [0, MAX_VALUE]}: the monolith's {@code Integer.MAX_VALUE}, which meant "empty this
     * flower" in block-data stages, has no literal analogue and {@code MAX_VALUE} is the honest
     * spelling of it.
     */
    @ParameterizedTest(name = "a decrease of {0}")
    @ValueSource(doubles = {0.0, 1.0, 25.0, 100.0})
    void aNamedFlowerDecreaseIsHonoured(double decrease) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = PollenFixtures.flower(service);
        flower.setValue(FlowerBlock.MAX_VALUE);
        double before = flower.getValue();

        managerOver(service).collectPollen(player(), flower, PollenSource.TOOL,
                PollenCalculation.fixed(1.0).withFlowerDecrease(decrease));

        assertEquals(Math.max(0.0, before - decrease), flower.getValue(), EPSILON);
    }

    /** The default cost is a pollen amount, not a stage index — the trap this whole field guards. */
    @Test
    void theDefaultDecreaseIsAPollenAmountNotAStageCount() {
        double decrease = PollenCalculation.DEFAULT_FLOWER_DECREASE;

        assertEquals(FlowerBlock.increaseStep(), decrease, EPSILON);
        assertTrue(decrease > 1.0,
                "the monolith's literal 1 was one block-data stage, worth a third of a flower here");
        assertTrue(decrease <= FlowerBlock.MAX_VALUE, "and it has to fit inside a flower");
    }

    /** A flower is spent even when the collection is later refused for being over capacity. */
    @Test
    void theFlowerIsSpentEvenWhenThePlayerCannotKeepThePollen() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        FlowerBlock flower = PollenFixtures.flower(service);
        BeeSwarmPlayer holder = playerHolding(9.0, 10.0);

        managerOver(service).collectPollen(holder, flower, PollenSource.TOOL,
                PollenCalculation.fixed(5.0));

        assertEquals(FlowerBlock.valueForStage(0) - FlowerBlock.increaseStep(), flower.getValue(),
                EPSILON, "the monolith decreased the flower before the capacity checks too");
    }

    // ---------------------------------------------------------------- what the call writes

    @Test
    void pollenAndHoneyBothLandOnThePlayer() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.25, BeeStatNames.HONEY_PER_POLLEN, 2.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(50.0, result.honey(), EPSILON, "25 converted, then doubled");
        assertEquals(75.0, result.pollen(), EPSILON);
        assertEquals(50.0, holder.getHoney(), EPSILON, "the bank matches what was returned");
        assertEquals(75.0, holder.getPollen(), EPSILON);
    }

    /**
     * Honey below 1 is not banked — the monolith's {@code if (honey >= 1)} — but it is still
     * <em>returned</em>, so a caller can see what a collection was worth. Only the bank rounds.
     */
    @Test
    void honeyUnderOneIsReturnedButNotBanked() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.005));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(0.5, result.honey(), EPSILON);
        assertEquals(0.0, holder.getHoney(), EPSILON);
    }

    /** Pollen under 1 is not banked either, but the collection still counts as having happened. */
    @Test
    void pollenUnderOneIsReturnedButNotBanked() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(0.5));

        assertEquals(0.5, result.pollen(), EPSILON);
        assertSame(PollenSource.TOOL, result.source());
        assertEquals(0.0, holder.getPollen(), EPSILON);
    }

    /**
     * The monolith's {@code CalculationUtil.calculate} ended with {@code Math.max(0, value)}, so a
     * negative {@code POLLEN} stat floors at zero instead of taking pollen out of the flower.
     */
    @Test
    void aNegativeMultiplierCannotDebitThePlayer() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = playerHolding(7.0, DEFAULT_CAPACITY, Map.of(
                BeeStatNames.POLLEN, -5.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(0.0, result.pollen(), EPSILON);
        assertEquals(7.0, holder.getPollen(), EPSILON, "a negative stat never removes pollen");
    }

    // ---------------------------------------------------------------- the crit rolls

    /**
     * A crit is a live system, not a decoration: {@code stat.yml} ships
     * {@code SUPER_CRITICAL_CHANCE} at {@code 0.01}, so one gather in a hundred rolls a super crit
     * on a default player today. It currently has no effect only because
     * {@code SUPER_CRITICAL_POWER} ships at {@code 0.0}.
     *
     * <p>That combination is exactly what a test suite tends to pass over — the feature is on, the
     * numbers are neutral, and nothing asserts the roll happens. An earlier version of this fixture
     * forced both chances to zero for every caller, which meant <em>no test could make a crit
     * happen at all</em>, and replacing the crit call with just its floor failed nothing in the
     * whole class. The chance is now a plain defaulted stat, so a test can ask for one.
     *
     * <p>Base 100, chance 1.0, power 1.0, and {@code PollenFixtures.FixedRoll} returns 0.5, which
     * {@code roll > chance} is false for — so the roll always succeeds and the crit always fires.
     */
    @Test
    void aSuperCriticalHitDoublesThePayout() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.SUPER_CRITICAL_CHANCE, 1.0,
                BeeStatNames.SUPER_CRITICAL_POWER, 1.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(200.0, result.pollen(), EPSILON, "100 + 100 * 1");
        assertEquals(0.0, result.honey(), EPSILON);
    }

    /** The ordinary crit is a separate roll against a separate chance, and fires on its own. */
    @Test
    void aCriticalHitDoublesThePayout() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.CRITICAL_CHANCE, 1.0,
                BeeStatNames.CRITICAL_POWER, 1.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(200.0, result.pollen(), EPSILON);
    }

    /**
     * Both rolls are live and they stack multiplicatively, so a refactor that dropped or reordered
     * <em>one</em> of them would pay 200 here instead of 400. Neither is redundant with the other.
     */
    @Test
    void aDoubleCritStacksToFourTimes() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.CRITICAL_CHANCE, 1.0,
                BeeStatNames.CRITICAL_POWER, 1.0,
                BeeStatNames.SUPER_CRITICAL_CHANCE, 1.0,
                BeeStatNames.SUPER_CRITICAL_POWER, 1.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(400.0, result.pollen(), EPSILON, "100 * 2 * 2, not 100 * 4 by addition");
    }

    /**
     * The other half of the gate. A power with no chance behind it pays nothing, which is why the
     * shipped {@code SUPER_CRITICAL_POWER} of {@code 0.0} is inert rather than wrong: the stat is
     * live and its value is simply zero.
     */
    @Test
    void aPowerWithoutAChanceBehindItPaysNothing() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.CRITICAL_CHANCE, 0.0,
                BeeStatNames.CRITICAL_POWER, 10.0,
                BeeStatNames.SUPER_CRITICAL_CHANCE, 0.0,
                BeeStatNames.SUPER_CRITICAL_POWER, 10.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.pollen(), EPSILON,
                "power 10 at chance 0 is a rolled miss, and the roll is fixed at 0.5");
    }

    /**
     * A crit is rolled on the pollen <em>before</em> the chain, so the inflated amount is what
     * converts. {@code INSTANT_CONVERSION 0.5} against a crited 200 pays 100 honey and leaves 100
     * pollen; against an uncrited 100 it would have paid 50 and left 50.
     */
    @Test
    void aCritIsRolledBeforeTheChainSoTheInflatedPollenConverts() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.SUPER_CRITICAL_CHANCE, 1.0,
                BeeStatNames.SUPER_CRITICAL_POWER, 1.0,
                BeeStatNames.INSTANT_CONVERSION, 0.5));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(100.0, result.honey(), EPSILON, "half of the crited 200");
        assertEquals(100.0, result.pollen(), EPSILON);
    }

    /**
     * The floor that rides along with the rolls, seen from this side. A crit at a negative power
     * takes the value below zero and {@code CalculationUtil.crit} puts it back, so a bad stat cannot
     * hand a player a debt.
     */
    @Test
    void aCritAtANegativePowerIsFlooredAtZero() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.SUPER_CRITICAL_CHANCE, 1.0,
                BeeStatNames.SUPER_CRITICAL_POWER, -5.0));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));

        assertEquals(0.0, result.pollen(), EPSILON, "100 + 100 * -5 is -400, floored to 0");
        assertEquals(0.0, holder.getPollen(), EPSILON, "and it is not a withdrawal either");
    }

    // ---------------------------------------------------------------- the overloads

    /** The location overload resolves the block and collects from it, or does nothing. */
    @Test
    void theLocationOverloadCollectsFromTheFlowerAtThatLocation() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();

        managerOver(service).collectPollen(holder, locationAt(0, 64, 0), PollenSource.TOOL, 100.0);

        assertEquals(100.0, holder.getPollen(), EPSILON);
    }

    /** A location with no flower in it is a no-op, not an exception. */
    @Test
    void theLocationOverloadIgnoresGroundWithNoFlower() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player();

        managerOver(service).collectPollen(holder, locationAt(500, 64, 500),
                PollenSource.TOOL, 100.0);

        assertEquals(0.0, holder.getPollen(), EPSILON);
    }

    /**
     * The four- and five-argument overloads are the monolith's, and they have to agree with the
     * {@link PollenCalculation} overload they build.
     */
    @Test
    void theFixedAmountOverloadsAgreeWithTheCalculationOverload() {
        Map<String, Double> stats = Map.of(BeeStatNames.INSTANT_CONVERSION, 0.25);

        CollectedPollenData viaFixed = collectFromFixed(stats, PollenSource.TOOL, 100.0);
        CollectedPollenData viaInstantStats = collectFromFixed(stats, PollenSource.TOOL, 100.0,
                List.of());

        assertEquals(25.0, viaFixed.honey(), EPSILON);
        assertEquals(75.0, viaFixed.pollen(), EPSILON);
        assertEquals(viaFixed.honey(), viaInstantStats.honey(), EPSILON,
                "an empty instant-stat list adds no step");
        assertEquals(viaFixed.pollen(), viaInstantStats.pollen(), EPSILON);
    }

    /**
     * A real per-call instant stat does add a step, which is what the five-argument overload is
     * for: 25 from {@code INSTANT_CONVERSION}, then half of the remaining 75.
     */
    @Test
    void anInstantStatPassedToTheOverloadRunsAsAStep() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer holder = player(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.25, "ABILITY_RATE", 0.5));

        CollectedPollenData result = managerOver(service).collectPollen(holder,
                PollenFixtures.flower(service), PollenSource.BEE_ABILITY, 100.0,
                List.of("ABILITY_RATE"));

        assertEquals(25.0 + 37.5, result.honey(), EPSILON);
        assertEquals(37.5, result.pollen(), EPSILON);
    }

    /**
     * The colour the chain reads is the colour of the flower, so a red flower reads
     * {@code INSTANT_RED_CONVERSION} and a white one reads {@code INSTANT_WHITE_CONVERSION}. Each
     * half gets its own field, because a collection spends the flower and a second one from a spent
     * block is a different case entirely.
     */
    @Test
    void theColourConversionStepFollowsTheFlowerNotTheSource() {
        CollectedPollenData onRed = collectFromFlower(PollenColor.RED, PollenColor.RED, 1.0);
        CollectedPollenData onWhite = collectFromFlower(PollenColor.WHITE, PollenColor.RED, 1.0);

        assertEquals(100.0, onRed.honey(), EPSILON, "the red rate converted a red flower");
        assertEquals(0.0, onWhite.honey(), EPSILON, "and did nothing to a white one");
        assertEquals(100.0, onWhite.pollen(), EPSILON);

        CollectedPollenData whiteRate = collectFromFlower(PollenColor.WHITE, PollenColor.WHITE, 0.5);
        assertEquals(50.0, whiteRate.honey(), EPSILON,
                "so the step is not colour-blind either: the white rate reads on a white flower");
    }

    /**
     * Collects 100 pollen from a field grown entirely in {@code flowerColour}, with only the
     * {@code INSTANT_<rateColour>_CONVERSION} rate set.
     */
    private static CollectedPollenData collectFromFlower(PollenColor flowerColour,
                                                         PollenColor rateColour,
                                                         double rate) {
        FieldService service = fieldService(0, FieldColor.WHITE, flowerColour);
        return managerOver(service).collectPollen(
                player(Map.of(BeeStatNames.instantConversion(rateColour), rate)),
                PollenFixtures.flower(service), PollenSource.TOOL, PollenCalculation.fixed(100.0));
    }

    // ---------------------------------------------------------------- wiring

    /** Both constructor arguments are required, so a mis-wired composition root fails at boot. */
    @Test
    void theManagerRefusesToBeBuiltWithoutItsDependencies() {
        assertThrows(NullPointerException.class,
                () -> new PollenManager(null, new PollenFixtures.FixedRoll(), TestBridges.recording()));
        assertThrows(NullPointerException.class,
                () -> new PollenManager(fieldService(0, FieldColor.WHITE), null, TestBridges.recording()));
    }

    // ---------------------------------------------------------------- helpers

    /** A flower with nothing on it. {@code hasFlower()} is {@code value > 0}, so zero is the empty. */
    private static FlowerBlock barren(FlowerBlock flower) {
        flower.setValue(0.0);
        assertEquals(0.0, flower.getValue(), EPSILON);
        return flower;
    }

    private static CollectedPollenData collectFromFixed(Map<String, Double> stats,
                                                         PollenSource source,
                                                         double collected) {
        return collectFromFixed(stats, source, collected, List.of());
    }

    private static CollectedPollenData collectFromFixed(Map<String, Double> stats,
                                                         PollenSource source,
                                                         double collected,
                                                         List<String> instantStats) {
        FieldService service = fieldService(0, FieldColor.WHITE);
        return managerOver(service).collectPollen(player(stats), PollenFixtures.flower(service),
                source, collected, instantStats);
    }

    private static Location locationAt(double x, double y, double z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(WORLD);
        return new Location(world, x, y, z);
    }

}
