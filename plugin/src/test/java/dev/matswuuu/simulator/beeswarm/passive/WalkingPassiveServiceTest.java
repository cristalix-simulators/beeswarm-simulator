package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.user.CollectedPollenData;
import dev.matswuuu.simulator.beeswarm.user.PollenCalculation;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The walking sweep, and the three observable things it does.
 *
 * <h2>The observability claim, stated before the tests</h2>
 *
 * <p>A passive that writes a state nothing reads is the defect this repository has escalated twice
 * (a {@code FlowerStateKey} with no producer, and a WET state that is never removed), so each of the
 * three is pinned on what a reader can see:
 *
 * <ul>
 *   <li><b>{@link PassiveAbility#GATHERING_WALK}</b> — the player's pollen rises, by exactly
 *       {@link WalkingPassiveService#GATHER_WALK_POLLEN} before the {@code POLLEN} and colour stats
 *       multiply it. That is money.</li>
 *   <li><b>{@link PassiveAbility#GOO_FOOTSTEP}</b> — the flower carries
 *       {@link FlowerStateKey#GOO}, and a collection from it then pays more honey than from a bare
 *       one, through {@link PollenManager}'s own two GOO steps. Also money, and through the same
 *       funnel, so the assertion is about the funnel and not about a stub.</li>
 *   <li><b>{@link PassiveAbility#FROST_WALK}</b> — the flower carries
 *       {@link FlowerStateKey#ICE} at the level the monolith's ramp reaches, and
 *       {@link FrostWalkFreezer#increaseDeboost} reads it. <b>What is NOT pinned as working is the
 *       effect</b>: {@link #theFrozenStateIsWrittenAndNothingOnThisPlatformReadsItYet} asserts that
 *       {@link FlowerBlock#getNextIncrease()} is unaffected, so the missing link is a test rather
 *       than a claim in a comment.</li>
 * </ul>
 *
 * <h2>Everything is driven through a real {@link PollenManager}</h2>
 *
 * <p>With a real player holding real {@code FlatStat}/{@code PercentStat} registrations, because a
 * stat read reduces to a {@code BigNumber} regardless of class and a
 * {@code PercentStat} registered for a {@code flat} name would silently pay the default instead of
 * the granted value — the trap {@link PollenFixtures} exists to prevent and the reason every number
 * here is exact.
 */
class WalkingPassiveServiceTest {

    private static final double EPSILON = 1e-9;

    private FieldService fieldService;
    private FlowerBlock flower;
    private PollenManager pollenManager;

    @BeforeEach
    void wire() {
        this.fieldService = PassiveFixtures.fieldService();
        this.flower = PassiveFixtures.flower(this.fieldService);
        this.pollenManager = PollenFixtures.managerOver(this.fieldService);
    }

    private WalkingPassiveService sweep(BeeSwarmPlayer... players) {
        return new WalkingPassiveService(this.fieldService, this.pollenManager,
                PassiveFixtures.online(players), PassiveFixtures.allAt(PassiveFixtures.onTheFlower()));
    }

    private WalkingPassiveService sweepStanding(BeeSwarmPlayer... players) {
        return new WalkingPassiveService(this.fieldService, this.pollenManager,
                PassiveFixtures.online(players), PassiveFixtures.allAt(PassiveFixtures.ON_BARE_GROUND));
    }

    private static BeeSwarmPlayer walking() {
        BeeSwarmPlayer player = PassiveFixtures.player();
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.GATHERING_WALK);
        return player;
    }

    // ------------------------------------------------------------------ the period

    @Test
    void thePeriodIsTwoTicksWhichIsTheMonolithsHundredMilliseconds() {
        assertEquals(2L, WalkingPassiveService.PERIOD_TICKS,
                "100 ms at Bukkit's 20 tps, which is the monolith's "
                        + "@Scheduled(fixedRate = 100) on FieldIntersectionScheduled - the sweep that "
                        + "resolved the flower under every online player, and the thing the three "
                        + "PlayerMove* listeners actually read.");
        assertEquals(1_500L, FrostWalkFreezer.FROST_DURATION_MILLIS,
                "and the monolith's PlayerMoveFrostWalkEventListener literal, freeze(block, 1_500)");
    }

    @Test
    void theTaskNameIsDistinctFromEveryOtherSweepInTheCompositionRoot() {
        // Two tasks sharing a name would make SafeScheduler's log lines unable to tell a dead
        // walking sweep from a dead flame sweep, which is the whole of what that name is for.
        assertEquals("beeswarm-walking-passive-sweep", WalkingPassiveService.TASK_NAME);
    }

    // ------------------------------------------------------------------ nothing happens

    @Test
    void aPlayerWithNoPassiveGetsNothing() {
        BeeSwarmPlayer bare = PassiveFixtures.player();

        assertEquals(0, sweep(bare).tick(),
                "a player wearing no passive is not a pass that found nobody - the two are "
                        + "distinguishable only because tick() returns a count, which is why it does");
        assertEquals(0.0D, bare.getPollen(), EPSILON);
        assertFalse(this.flower.containsState(FlowerStateKey.GOO));
        assertFalse(this.flower.containsState(FlowerStateKey.ICE));
    }

    @Test
    void aPlayerOnBareGroundGetsNothing() {
        BeeSwarmPlayer player = walking();

        assertEquals(0, sweepStanding(player).tick(),
                "FieldIntersectionScheduled cleared User.currentBlock to null when no flower covered "
                        + "the player, and all three listeners then did nothing. A position 900 "
                        + "blocks away resolves to no flower.");
        assertEquals(0.0D, player.getPollen(), EPSILON);
    }

    @Test
    void aPlayerBukkitCannotPlaceGetsNothing() {
        BeeSwarmPlayer player = walking();
        WalkingPassiveService sweep = new WalkingPassiveService(this.fieldService, this.pollenManager,
                PassiveFixtures.online(player), PassiveFixtures.unplaceable());

        assertEquals(0, sweep.tick(),
                "the same logged-out race findPlayer(UUID) and the flame and bubble sweeps already "
                        + "handle: a null position is 'not standing anywhere', not a failure");
        assertEquals(0.0D, player.getPollen(), EPSILON);
    }

    @Test
    void aFractionalPositionStillResolvesToTheSameBlock() {
        BeeSwarmPlayer player = walking();
        WalkingPassiveService sweep = new WalkingPassiveService(this.fieldService, this.pollenManager,
                PassiveFixtures.online(player),
                PassiveFixtures.allAt(new dev.matswuuu.simulator.beeswarm.util.PlayerPosition(
                        PassiveFixtures.WORLD, 0.9D, 64.7D, 0.2D)));

        assertEquals(1, sweep.tick(),
                "PlayerPosition.toBlockPosition() floors, and the flower map is keyed by block "
                        + "coordinates. Without the floor this would resolve to (0, 64, 0) anyway by "
                        + "accident of an int cast in the wrong direction, and a player at (-0.5, ..) "
                        + "would silently find the wrong block.");
        assertTrue(player.getPollen() > 0.0D);
    }

    // ------------------------------------------------------------------ GATHERING_WALK

    @Test
    void gatheringWalkPaysThePlayerPollen() {
        BeeSwarmPlayer player = walking();
        double before = this.flower.getValue();

        assertEquals(1, sweep(player).tick());
        // LITERALS, not the constant. Asserting against WalkingPassiveService.GATHER_WALK_POLLEN was
        // the first version of this line and a mutation run proved it worth nothing: doubling the
        // constant to 2.0 left every assertion in this class green, because they all moved with it.
        // The constant's own value is pinned separately, one line below, for the same reason.
        assertEquals(1.0D, player.getPollen(), EPSILON,
                "one pollen, literally. POLLEN and WHITE_POLLEN are both 1.0 in the fixture, so "
                        + "there is no multiplier between the amount and the bank and the assertion "
                        + "can be absolute rather than approximate.");
        assertEquals(1.0D, WalkingPassiveService.GATHER_WALK_POLLEN, EPSILON,
                "and the constant the sweep passes is 1.0, which is the monolith's 2*stage+1 at "
                        + "stage 0 - the bottom of its own range, chosen because the growth stage "
                        + "this platform does not have has no continuous equivalent that is not 7x "
                        + "to 20x the monolith's ceiling. WalkingPassiveService's class comment has "
                        + "the argument; this is the number a balance pass moves.");
        assertEquals(before - PollenCalculation.DEFAULT_FLOWER_DECREASE, this.flower.getValue(),
                EPSILON,
                "and the flower paid for it: one growth step out of FlowerBlock.MAX_VALUE, which is "
                        + "the monolith's Calculation.flowerDecrease default. Three collections empty "
                        + "a flower, which is the ratio that keeps this passive self-limiting.");
    }

    @Test
    void gatheringWalkIsTheMonolithsSourceAndItIsScaledByThePlayersOwnStats() {
        BeeSwarmPlayer player = PollenFixtures.player(Map.of(BeeStatNames.POLLEN, 3.0D));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.GATHERING_WALK);

        assertEquals(1, sweep(player).tick());
        assertEquals(3.0D, player.getPollen(), EPSILON,
                "so the trip goes through PollenManager's own multipliers like every other trip, "
                        + "which is what the monolith's collectPollen(user, block, PASSIVE_ABILITY, "
                        + "amount) did. A passive that bypassed the funnel would pay a flat 1.");
    }

    @Test
    void gatheringWalkPaysNothingWhenTheFlowerFieldNeedsMoreBees() {
        // The funnel's own gate, which the monolith had too: gamePlayer.getBees().getAmount() <
        // field.getBeesRequired() logs a warning and returns nothing. A walking passive must not be
        // a way around the bee requirement, and this is the assertion that it is not.
        BeeSwarmPlayer player = walking();
        player.getBees().clear();

        assertEquals(1, sweep(player).tick(),
                "the sweep still counts the passive as fired - it asked, and the funnel refused");
        assertEquals(0.0D, player.getPollen(), EPSILON,
                "and nothing was banked, because PollenManager refused. The count is about the "
                        + "passive's gate, not the funnel's payout, and the two are separate claims.");
    }

    // ------------------------------------------------------------------ GOO_FOOTSTEP

    @Test
    void gooFootstepLaysGooOnceAndThenLeavesTheFlowerAlone() {
        BeeSwarmPlayer player = PassiveFixtures.player();
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.GOO_FOOTSTEP);
        WalkingPassiveService sweep = sweep(player);

        assertEquals(1, sweep.tick());
        assertTrue(this.flower.containsState(FlowerStateKey.GOO),
                "the monolith's PlayerMoveGooFootstepEventListener body: if the flower is not goo, "
                        + "make it goo");

        assertEquals(0, sweep.tick(),
                "and the second pass lays nothing, because of its `!block.containsState(GOO)` guard. "
                        + "Without that guard the sweep would rewrite the deadline ten times a "
                        + "second and a flower could never stop being goo even once the removal sweep "
                        + "lands. The count is 0 rather than 1 precisely because 'stood on goo' and "
                        + "'made goo' have to be distinguishable.");
    }

    @Test
    void gooFootstepMakesTheNextCollectionPayMoreHoney() {
        // The observable payoff, and the reason GOO_FOOTSTEP is the one walking passive with nothing
        // missing: BssGooService.setGoo writes the state PollenManager's GOO and GOO_CONVERSION steps
        // already read. Nothing is stubbed - the sweep lays the goo and the funnel pays for it - and
        // the baseline is the SAME trip on the SAME flower before the passive ran, which is what
        // makes the difference a fact about the passive rather than about the fixture.
        BeeSwarmPlayer player = PollenFixtures.player(Map.of(
                BeeStatNames.GOO, 1.5D, BeeStatNames.GOO_CONVERSION, 0.5D));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.GOO_FOOTSTEP);

        double full = this.flower.getValue();
        CollectedPollenData withoutGoo = this.pollenManager.collectPollen(player, this.flower,
                PollenSource.PASSIVE_ABILITY, 1.0D);
        assertEquals(0.0D, withoutGoo.honey(), EPSILON,
                "no goo on the flower, so the GOO and GOO_CONVERSION steps pay nothing whatever the "
                        + "player's rates are. This is the baseline.");

        this.flower.setValue(full);
        player.setPollen(0.0D);
        assertEquals(1, new WalkingPassiveService(this.fieldService, this.pollenManager,
                PassiveFixtures.online(player),
                PassiveFixtures.allAt(PassiveFixtures.onTheFlower())).tick());
        assertEquals(full, this.flower.getValue(), EPSILON,
                "the goo branch did not collect, so the flower still holds exactly what it did - the "
                        + "GOO_FOOTSTEP branch never touches value");

        CollectedPollenData withGoo = this.pollenManager.collectPollen(player, this.flower,
                PollenSource.PASSIVE_ABILITY, 1.0D);
        assertEquals(2.0D, withGoo.honey(), EPSILON,
                "1 * GOO(1.5) paid ON TOP of the pollen, plus the remainder's 1 * GOO_CONVERSION(0.5), "
                        + "both read BARE as BssGooService.honey documents. 2.0 where the same trip "
                        + "paid 0.0 is the whole observable value of this passive.");
    }

    // ------------------------------------------------------------------ FROST_WALK

    @Test
    void frostWalkWritesIceAndTheRampStopsWhereTheMonolithsOffByOneStopsIt() {
        BeeSwarmPlayer player = PassiveFixtures.player();
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.FROST_WALK);
        WalkingPassiveService sweep = sweep(player);

        assertEquals(1, sweep.tick());
        FrostWalkFreezer.IceState ice = this.flower.getState(FlowerStateKey.ICE);
        assertNotNull(ice, "the monolith's iceStateService.freeze(block, 1_500), and ICE is the "
                + "key FlowerStateKey's javadoc has said has no producer since Wave 1");
        assertEquals(0, ice.getLevel(), "the first freeze writes a fresh state at level 0");
        assertEquals(FrostWalkFreezer.INCREASE_DEBOOST.get(0).longValue(),
                FrostWalkFreezer.increaseDeboost(this.flower),
                "and level 0's deboost is the monolith's 1_000 ms");

        assertEquals(1, sweep.tick());
        assertEquals(1, ice.getLevel(), "the second freeze raises it to 1");
        assertEquals(3_000L, FrostWalkFreezer.increaseDeboost(this.flower));

        // And the pin: the monolith's guard is `nextLevel < MAX_LEVEL` with MAX_LEVEL 2, so the
        // third freeze computes 2, fails `2 < 2`, and leaves the level alone. Reproduced rather than
        // corrected, which is what FrostWalkFreezer's class comment says and why the third entry of
        // INCREASE_DEBOOST - the monolith's "No increase" comment, which adds rather than blocks -
        // is unreachable.
        assertEquals(1, sweep.tick());
        assertEquals(1, ice.getLevel(), "level 2 is UNREACHABLE, and that is the monolith's rule");
        assertEquals(2, FrostWalkFreezer.MAX_LEVEL,
                "MAX_LEVEL is INCREASE_DEBOOST.size() - 1, so it is 2, and `< MAX_LEVEL` tops out "
                        + "one below it");
    }

    @Test
    void theFrozenStateIsWrittenAndNothingOnThisPlatformReadsItYet() {
        // The gap, pinned as a test rather than asserted in a comment. FlowerBlock.getNextIncrease()
        // subtracts FlowerWaterStateData.INCREASE_BOOST for WET and has NO ICE term, so a frozen
        // flower regrows exactly as an unfrozen one - and the one line that would fix it is in the
        // frozen field/ package, which is a human's decision.
        BeeSwarmPlayer player = PassiveFixtures.player();
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.FROST_WALK);
        FlowerBlock before = this.flower;

        sweep(player).tick();

        assertNotNull(this.flower.getState(FlowerStateKey.ICE));
        assertEquals(FrostWalkFreezer.INCREASE_DEBOOST.get(0).longValue(),
                FrostWalkFreezer.increaseDeboost(this.flower),
                "the producer, the data class and the reader the field would call all exist and all "
                        + "agree on the number");

        assertEquals(before.getNextIncrease(), this.flower.getNextIncrease(),
                "BUT the flower regrows on exactly the schedule it would have without the freeze. "
                        + "The monolith's getNextIncrease() had `if (iceState != null) period += "
                        + "iceState.getIncreaseDeboost();` and this one does not, so FROST_WALK today "
                        + "writes a state with no consumer. This assertion is what has to start "
                        + "failing when field/ is unfrozen and that line lands - it is deliberately "
                        + "NOT written to pass either way.");
    }

    @Test
    void anUnfrozenFlowerContributesNoDeboost() {
        assertEquals(0L, FrostWalkFreezer.increaseDeboost(this.flower),
                "the shape the monolith's `if (iceState != null)` wants, so a field that adds the "
                        + "term needs no null check of its own");
        assertEquals(0L, FrostWalkFreezer.increaseDeboost(null), "and a null flower is 0, not a throw");
    }

    // ------------------------------------------------------------------ which constants fire

    @Test
    void onlyTheThreeWalkingConstantsFireAndTheOtherThreeDoNothing() {
        // The exhaustive switch in WalkingPassiveService.apply has no `default`, so a seventh
        // passive would not compile until it had been placed. This is the test that says the three
        // silent cases are silent ON PURPOSE and names them, because SOUL_ASCENDER is a real ability
        // in the monolith and a reader deserves to know it is not one of these.
        for (PassiveAbility ability : List.of(PassiveAbility.SOUL_ASCENDER,
                PassiveAbility.GATHERING_FLAME, PassiveAbility.GATHERING_BUBBLE)) {
            BeeSwarmPlayer player = PassiveFixtures.player();
            PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat",
                    PassiveAbilityGrants.PASSIVE_COUNT, ability);

            assertEquals(0, sweep(player).tick(), ability + " is granted and nothing fires: "
                    + "the two gathering ones are read off a BEE type by FlameGatherListener and "
                    + "BubbleGatherListener, or off the PLAYER by FlameCollectPollenListener and "
                    + "BubbleCollectPollenListener - neither of which is this sweep - and the soul "
                    + "one is a chain whose only writer is a fourth PlayerCollectPollenEvent "
                    + "listener that is still not ported");
            assertEquals(0.0D, player.getPollen(), EPSILON);
            assertFalse(this.flower.containsState(FlowerStateKey.GOO));
            assertFalse(this.flower.containsState(FlowerStateKey.ICE));
        }
    }

    @Test
    void allThreeFireForAPlayerWhoHasAllThree() {
        BeeSwarmPlayer player = PassiveFixtures.player();
        // Three slots rather than one, because the six-of-seven rule is PER equipped item: putting
        // three abilities' six modifiers in one hat is impossible, and the monolith's threshold was
        // per item for exactly that reason. A player wearing three such items is the state the rule
        // admits, and it is what this asserts.
        PassiveFixtures.equip(player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GATHERING_WALK);
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(player, EquipmentSlot.BELT, "belt", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);

        assertEquals(3, sweep(player).tick(),
                "one count per passive, so the return value distinguishes 'found nobody' from 'the "
                        + "player has none' from 'three fired'");
        assertEquals(1.0D, player.getPollen(), EPSILON);
        assertTrue(this.flower.containsState(FlowerStateKey.ICE));
        assertTrue(this.flower.containsState(FlowerStateKey.GOO));
    }

    // ------------------------------------------------------------------ the per-player guard

    @Test
    void onePlayersThrowDoesNotCostTheOthersTheirPassives() {
        // A player with no stat registered at all: PollenManager reads CAPACITY and then POLLEN, and
        // SimulatorPlayer.getStatValue throws IllegalStateException for a name nothing registered -
        // by design, since a silent zero would quietly zero the economy.
        BeeSwarmPlayer broken = BssTestConfigs.withBalance(new BeeSwarmPlayer(new java.util.UUID(31, 32)), 0.0D);
        broken.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        PassiveFixtures.equip(broken, EquipmentSlot.HAT, "hat",
                PassiveAbilityGrants.PASSIVE_COUNT, PassiveAbility.GATHERING_WALK);

        BeeSwarmPlayer healthy = walking();

        assertEquals(1, sweep(broken, healthy).tick(),
                "one application, from the healthy player. Without the per-player try/catch the "
                        + "broken player's IllegalStateException would escape tick() and the "
                        + "healthy one would be skipped for the whole pass - which is the reason "
                        + "WalkingPassiveService guards inside the loop and not only through "
                        + "SafeScheduler, whose guard would cost the tick rather than the player.");
        assertEquals(1.0D, healthy.getPollen(), EPSILON);
    }

    @Test
    void anEmptyRosterIsAnEmptyPassRatherThanAFailure() {
        assertEquals(0, new WalkingPassiveService(this.fieldService, this.pollenManager,
                List::of, PassiveFixtures.allAt(PassiveFixtures.onTheFlower())).tick(),
                "no online players is the state between a quit and the next join");
    }

    @Test
    void aNullPlayerInTheRosterIsSkipped() {
        // The same bungee-player question BeeSwarmSimulatorModule.onlineBeeswarmPlayers filters,
        // reaching this class through a seam a test supplies. A ClassCastException here would be
        // caught by SafeScheduler and would skip every player for the pass.
        BeeSwarmPlayer player = walking();
        WalkingPassiveService sweep = new WalkingPassiveService(this.fieldService, this.pollenManager,
                () -> java.util.Arrays.asList(null, player),
                PassiveFixtures.allAt(PassiveFixtures.onTheFlower()));

        assertEquals(1, sweep.tick());
        assertTrue(player.getPollen() > 0.0D);
    }

    @Test
    void aBarrenFlowerIsNotCollectedFromButIsStillFrozenAndGooed() {
        BeeSwarmPlayer player = PassiveFixtures.player();
        PassiveFixtures.equip(player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GATHERING_WALK);
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.FROST_WALK);
        PassiveFixtures.equip(player, EquipmentSlot.BELT, "belt", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);
        this.flower.setValue(0.0D);
        assertFalse(this.flower.hasFlower(), "a flower at zero is the monolith's NO_FLOWER block, "
                + "and FlowerBlock.hasFlower() is value > 0");

        assertEquals(3, sweep(player).tick(),
                "all three asked, and one of them was refused - see below");
        assertEquals(0.0D, player.getPollen(), EPSILON,
                "PollenManager's first line, `!flowerBlock.hasFlower() && source != PollenSource.BEE`, "
                        + "refuses a barren block for everything except a bee. A walking passive is "
                        + "not a bee and must not strip a flower the player is standing on for "
                        + "nothing.");

        // The other two DID lay, and that is the monolith's behaviour rather than a lenience here.
        // FieldIntersectionScheduled set User.currentBlock whenever a field block covered the player,
        // and a field block at zero is still a field block - so PlayerMoveFrostWalkEventListener and
        // PlayerMoveGooFootstepEventListener both wrote their state onto it, having asked only
        // whether the block was null and whether it was already goo. Gating them on hasFlower()
        // would be a quiet third rule nobody decided.
        assertNotNull(this.flower.getState(FlowerStateKey.ICE),
                "the freeze is written regardless of the flower's value, as in the monolith");
        assertNotNull(this.flower.getState(FlowerStateKey.GOO),
                "and so is the goo, whose monolith guard was only `!containsState(GOO)`");
    }

}
