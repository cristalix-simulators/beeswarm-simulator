package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionListener;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The trigger, end to end through the platform's own zone state machine.
 *
 * <h2>What is production code under test here, and what is a seam</h2>
 *
 * <p>Almost all of it:
 *
 * <ul>
 *   <li>{@link HiveManager} — production, unmodified.</li>
 *   <li>{@link HiveZone} — production, over a test-seam point. The world read is behind
 *       {@code BaseWorld}/{@code WorldPoint}, which need {@code ru.cristalix.core:bukkit-api} and so
 *       cannot be on this classpath.</li>
 *   <li>{@link ZoneIntersectionService} — <b>the platform's own</b>, constructed and driven here
 *       exactly as {@code SimulatorModule.preInit()} constructs and schedules it. This is the part
 *       that matters: the JOIN/LEAVE diff, the {@code playersInZone} bookkeeping and the
 *       "already inside when the server starts" behaviour are all the platform's, and driving
 *       {@code updateStates()} rather than calling {@code onEnter} by hand is what makes this a test
 *       of the <em>trigger</em> rather than of a callback.</li>
 *   <li>{@link ServerBeeEntityController}, {@link PollenConversionService},
 *       {@link ServerBeeHiveHandler} and {@link BeeTypeAmounts} — production, wired in the
 *       composition root's order.</li>
 * </ul>
 *
 * <p>Substituted, and only this: the Bukkit player entity, the hive slot coordinate, and the
 * per-bee production amount. Each is named where it is substituted, and
 * {@link #theProductionAmountIsTheShippedCatalogueAndNotAConstant()} measures the stand-in against
 * the real catalogue so it cannot quietly become a balance decision.
 *
 * <h2>Why {@code Bukkit.setServer} and what it costs</h2>
 *
 * <p>{@code ZoneIntersectionListener.getPlayers()} is {@code Bukkit.getOnlinePlayers()} mapped
 * through {@code Player.getBungeePlayer()}, and the platform's {@code onPlayerQuit} resolves players
 * the same way. Neither has a seam to override — both are the platform's own implementation — so the
 * only way to drive the real state machine is to give {@code Bukkit} a server.
 *
 * <p>{@code Bukkit.setServer} is a one-way global assignment: a second call throws
 * {@code UnsupportedOperationException("Cannot redefine singleton Server")}. Several other test
 * classes in this module already install one behind an
 * {@code if (Bukkit.getServer() == null)} guard, so this class follows the same pattern and
 * <b>does not</b> assume it was the one that installed it: it reconfigures whichever server is
 * present. That is why the online-player and {@code getPlayer} stubs are in {@link #setUp()} rather
 * than a {@code @BeforeAll} — a class that ran earlier may have installed a server whose
 * {@code getOnlinePlayers()} answers nothing.
 */
class HiveManagerTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(0xBEE, 29L);
    private static final String WORLD = "apiary";

    /**
     * Where the map's {@code hiveconvert} point is, and where the fixture player starts.
     *
     * <p>The same value, so the default fixture state is <b>inside</b> the zone. That is deliberate:
     * a test that asserts nothing about position is then asserting the interesting case, and a test
     * that moves the player has moved them somewhere specific on purpose.
     */
    private static final V3 ON_THE_HIVE = new V3(10, 64, 20);

    /** Clear of the zone on every axis: 30 is far past the 2.375 half-width and the 3 height. */
    private static final V3 OFF_THE_HIVE = new V3(40, 64, 40);

    /**
     * The stand-in for the hive slot, and the player's own position.
     *
     * <p>The same coordinate for both, so a batch is a pure arrival count. That keeps this class
     * about the trigger; the travel arithmetic is {@code CoreLoopIntegrationTest}'s subject and is
     * measured there.
     */
    private static final V3 SLOT = ON_THE_HIVE.copy();

    /**
     * How much pollen the converting fixture banks.
     *
     * <p>30 against {@link FixedProduction#amount}'s 20, and the ratio is the point: the first spin
     * cannot convert more than the bee produced, so it takes 20 and leaves 10, and the second spin
     * finds only 10. That is {@code Math.min(production, available)} in
     * {@link PollenConversionService} doing visible work in a test whose subject is the trigger, and
     * a bank of exactly 20 would collapse the two spins into one and hide it.
     *
     * <p>Deliberately <b>not</b> enormous. The spin is arrival-gated at 52 landings, so a large bank
     * would need dozens of spins before the drain-to-zero stop fired, and this class is about whether
     * a zone entry produces a payout rather than about how many.
     */
    private static final double BANK = 30.0;

    private BeeSwarmPlayer player;
    private ServerBeeEntityController controller;
    private RecordingHive hive;
    private FixedProduction production;
    private ServerBee bee;

    /** The platform's zone service holding this test's manager. See {@link #tick()}. */
    private ZoneIntersectionService zones;

    /** The fixture player's position, mutated by the tests that move them. */
    private V3 position;

    @BeforeEach
    void setUp() {
        // withBalance(0.0): honey is a GameResource since the shop landed, so a player holding none
        // reads zero from getHoney() and every assertion about honey below would be about nothing.
        this.player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        this.player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        this.player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));

        SimulatorWorld world = mock(SimulatorWorld.class);
        when(world.getId()).thenReturn(WORLD);
        this.player.setCurrentWorld(world);

        this.position = ON_THE_HIVE.copy();
        this.controller = new FixtureController(() -> this.position);
        this.production = new FixedProduction();
        this.hive = new RecordingHive(this.controller, this.production,
                id -> PLAYER_ID.equals(id) ? this.player : null);

        installBukkitPlayer();

        this.zones = new ZoneIntersectionService();
        register(this.zones, new HiveZone(WORLD, ON_THE_HIVE));

        this.bee = new ServerBee(this.player.getBees().get(0));
        this.bee.setPosition(ON_THE_HIVE.copy());
    }

    // ---------------------------------------------------------------- the loop closes

    /**
     * <b>The loop closes.</b> A player standing on the zone starts converting, a bee flies out,
     * spins 720&deg;, the payout reaches {@link PollenConversionService}, and the player's honey
     * rises — with every link in between production code and the platform's own zone state machine
     * deciding that the player entered.
     *
     * <p>This is the test slice 12 could not write. It recorded that {@code setConverting} had no
     * caller, so the whole payout was reachable only by a test calling it by hand. Here nothing
     * calls it by hand: the platform's service holds a {@link HiveManager}, {@link #tick()} is
     * {@code updateStates()} followed by the bee tick, and the honey is a consequence.
     *
     * <p>No tick count is pinned, and the bank is sized so the whole thing fits a small budget: the
     * spin is arrival-gated at 52 landings, so a 1000-pollen bank would need fifty of them — about
     * 2650 ticks — before the drain-to-zero stop fired, and pinning that here would duplicate a
     * constant {@code YAW_PER_LANDING} owns and would fail for the wrong reason when it is
     * re-derived. The arrival arithmetic is measured in {@code CoreLoopIntegrationTest}. What matters
     * here is that the trigger produced a payout at all.
     *
     * <p>The bank is 30 against a production of 20, which is the {@code Math.min(production,
     * available)} clamp doing visible work: the first spin can only convert 20, and the second finds
     * 10 and takes those. A bank of exactly 20 would hide the clamp behind a single spin.
     */
    @Test
    void aPlayerOnTheZoneConvertsAndTheHivePaysThem() {
        this.player.setPollen(BANK);

        runUntil(() -> this.hive.notices.size() >= 2, 500,
                "the hive to pay out and then stop itself");

        assertEquals(List.of(true, false), this.hive.notices,
                "the platform's zone service started the hive on the first tick the player was inside "
                        + "it, and the hive stopped itself when the bank ran dry. These are the "
                        + "setConverting calls, and HiveManager is the ONLY caller of that method in "
                        + "the repository - which is the gap this slice closed");
        assertEquals(2, this.production.asked.size(),
                "two 720 degree spins: the first converted 20 of the 30 banked and the second the 10 "
                        + "that was left, which is the Math.min(production, available) clamp and not "
                        + "two full payouts");
        assertEquals(0.0, this.player.getPollen(), EPSILON,
                "so the bank is empty, which is what stopped the hive: PollenConversionService clears "
                        + "an unusable remainder and calls setConverting(false)");
        assertEquals(BANK, this.player.getHoney(), EPSILON,
                "and every pollen came back as honey at a rate of 1 and 1 honey per pollen: the "
                        + "payout the bee-type slice proved reachable by calling setConverting "
                        + "directly, reached here through the zone");
    }

    /**
     * A player who walks <b>off</b> the zone stops converting, and no further spin pays out.
     *
     * <p>The other half of the trigger, and the half that is a no-op in the other direction if it is
     * missing: without {@code onExit} the bee would keep orbiting a hive its player has left. The
     * honey figure is the observable rather than the handler's state, because the handler's
     * converting map is private and the money is the thing a player would notice.
     */
    @Test
    void aPlayerWhoLeavesTheZoneStopsConverting() {
        this.player.setPollen(BANK);
        // Run until the hive has actually paid, so "they were converting" is a measured fact rather
        // than an assumption: a single tick starts the hive but a spin is 52 landings.
        runUntil(() -> this.player.getHoney() > 0.0, 500, "the first hive payout");

        this.position = OFF_THE_HIVE.copy();
        tick();

        int spinsAtExit = this.production.asked.size();
        assertTrue(this.player.getHoney() > 0.0,
                "the player was converting before they left, or this test proves nothing about "
                        + "stopping them");

        // 100 ticks is nearly two full 52-landing spins, so a hive that had kept running would have
        // paid again inside this window.
        for (int i = 0; i < 100; i++) {
            tick();
        }

        assertEquals(spinsAtExit, this.production.asked.size(),
                "after they left no further spin paid out, so onExit reached setConverting(false), the "
                        + "handler declined the bee, and the chain moved on to the swarm");
    }

    // ---------------------------------------------------------------- the trigger's two guards

    /**
     * Entering with an empty bank is <b>refused</b>, not started.
     *
     * <p>The asymmetry with leaving is the monolith's and is easy to lose: its
     * {@code onCollisionStateChange} sent a "not enough pollen" message and returned before
     * {@code setConverting}, so a player with nothing banked was never left spinning a hive that pays
     * zero forever. The message is gone — there is no i18n layer in this repository — and the return
     * is not.
     */
    @Test
    void enteringWithAnEmptyBankIsRefusedRatherThanStartingAnEmptyHive() {
        this.player.setPollen(0.0);

        tick();
        tick();

        assertEquals(List.of(), this.hive.notices,
                "a player with nothing to convert must not be left spinning an empty hive. The "
                        + "monolith's early return is kept and only its message is dropped");
        assertEquals(0, this.production.asked.size(), "and no spin ran");
        assertEquals(0.0, this.player.getHoney(), EPSILON);
    }

    /**
     * Exactly at the threshold the player <b>is</b> admitted.
     *
     * <p>The guard is {@code pollen < MINIMUM_POLLEN}, not {@code <=}. Getting that operator wrong
     * would strand a player holding precisely one unit of pollen outside the hive forever, and no
     * other test in the repository would notice: every fixture that reaches a conversion grants a
     * million. The boundary is asserted because it is the only place the difference is visible.
     */
    @Test
    void aPlayerAtExactlyTheMinimumIsAdmitted() {
        this.player.setPollen(PollenConversionService.MINIMUM_POLLEN);

        tick();

        assertEquals(List.of(true), this.hive.notices,
                "the guard reads pollen < MINIMUM_POLLEN, so a player holding exactly one unit is "
                        + "admitted. Reading it as <= would strand them");
    }

    /**
     * A position lookup that throws costs one player, not the platform's zone task.
     *
     * <p>{@code isIntersecting} runs inside {@code ZoneIntersectionService.updateStates()}, which
     * {@code SimulatorModule.preInit()} registers as a <b>plain</b> {@code runTaskTimer} — verified
     * in the resolved plugin jar, where the call takes a bare method reference with no
     * {@code SafeScheduler} guard on it. Bukkit permanently cancels a repeating task the first time
     * it throws, silently. So a predicate that threw would not cost one tick; it would stop every
     * zone-intersection feature in the game for the rest of the server's life, with nothing in the
     * log saying why.
     *
     * <p>Asserted by making the seam throw, which is also why the catch lives in {@code HiveManager}
     * rather than being left to a caller that does not exist.
     */
    @Test
    void aPositionLookupThatThrowsCostsOnePlayerAndNotTheZoneTask() {
        ServerBeeEntityController throwing = new FixtureController(() -> {
            throw new IllegalStateException("the seam the composition root supplies went wrong");
        });
        HiveManager manager = new HiveManager(throwing, new HiveZone(WORLD, ON_THE_HIVE),
                who -> throwing.getPlayerPosition(who.getId()));

        assertDoesNotThrow(() -> manager.isIntersecting(this.player),
                "a throw here would land in an unguarded runTaskTimer and permanently cancel the "
                        + "platform's zone task, taking every zone feature in the game with it and "
                        + "logging nothing about why");
        assertFalse(manager.isIntersecting(this.player),
                "and the answer is 'outside the zone', which costs this player one tick");
    }

    /**
     * A missing {@link BeeHiveHandler} warns and costs the task nothing.
     *
     * <p>The composition root builds {@code HiveManager} <b>after</b> {@code ServerBeeHiveHandler},
     * so this is unreachable in production — which is exactly why it must be a warning rather than
     * an exception. An NPE here would land in the same unguarded {@code runTaskTimer}, and Bukkit's
     * response to a throwing repeating task is to cancel it permanently and say nothing. That is
     * worse than a player not converting, and it is why every other
     * {@code getHandler(BeeHiveHandler.class)} caller in this repository null-checks too.
     *
     * <p>The manager is registered into a <b>fresh</b> service so the entry is unambiguous, and the
     * assertion is that the platform's own bookkeeping still happened: only the game's response was
     * skipped, and the task survived.
     */
    @Test
    void aMissingHiveHandlerWarnsRatherThanCancellingThePlatformsZoneTask() {
        this.player.setPollen(1_000.0);
        // A controller with an EMPTY chain: the manager is registered, the predicate is true, and
        // there is nothing behind it to convert with.
        ServerBeeEntityController bare = new FixtureController(() -> this.position);
        ZoneIntersectionService lonely = new ZoneIntersectionService();
        HiveManager manager = new HiveManager(bare, new HiveZone(WORLD, ON_THE_HIVE),
                who -> bare.getPlayerPosition(who.getId()));
        lonely.addListener(manager);

        assertDoesNotThrow(lonely::updateStates,
                "updateStates() has no SafeScheduler guard on it, so a throw from a missing handler "
                        + "would permanently cancel the zone task for the whole server");
        assertEquals(Set.of(PLAYER_ID), manager.getPlayersInZone(),
                "the platform still tracked the entry; only the game's response to it was skipped, "
                        + "which is the difference between a warned-about tick and a dead task");
    }

    // ---------------------------------------------------------------- the absent point

    /**
     * A map with no {@code hiveconvert} point is a no-op, not a boot failure.
     *
     * <p>The design slice 4 settled. The monolith's {@code requireLocation("hiveconvert")} is a thin
     * wrapper over {@code BaseWorld.getPoint(...).orElseThrow()} and throws
     * {@code IllegalStateException("No location found for %s")} — verified in the resolved
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where the static
     * {@code requireLocation(Iterable<BaseWorld>, String)} walks the worlds, keeps the first
     * {@code getPoint(name)} that is present, and throws when none is. The construction happens inside
     * {@code registerBeans()}, before {@code postInit()} has started the bee tick, so that throw would
     * take the plugin down before a single player could log in.
     *
     * <p>Asserted three ways, and the middle one is the point: the player is standing exactly on the
     * coordinates the point <em>would</em> have had and nothing happens. A zone that defaulted to
     * "everybody is inside", or that threw, fails here.
     */
    @Test
    void aMapWithNoHiveconvertPointIsANoOpRatherThanABootFailure() {
        this.player.setPollen(1_000.0);
        ZoneIntersectionService empty = new ZoneIntersectionService();
        HiveManager manager = new HiveManager(this.controller, new HiveZone((HiveZone.Resolved) null),
                who -> this.controller.getPlayerPosition(who.getId()));
        empty.addListener(manager);

        assertDoesNotThrow(empty::updateStates,
                "the platform's zone task runs updateStates() on a timer; a throw from a zone that "
                        + "does not exist would cancel it and every other zone with it");
        assertEquals(Set.of(), manager.getPlayersInZone(),
                "no point, no zone, and the player is standing on the coordinates it would have had");
        assertEquals(List.of(), this.hive.notices, "so no hive was ever started");
        assertEquals(0, this.production.asked.size(), "and no spin ran");
        assertEquals(0.0, this.player.getHoney(), EPSILON);
    }

    // ---------------------------------------------------------------- the platform's share

    /**
     * A player already standing on the zone when the server starts is admitted without taking a step.
     *
     * <p>Platform behaviour, and the one case where it and the monolith agree in a player's favour.
     * The monolith's Wada zone fired {@code CollisionState.JOIN} from a collision pass, so a player
     * logging in on the hive got the same JOIN. The platform derives it by diffing against an empty
     * {@code playersInZone} on the first tick of its four-tick task.
     *
     * <p>It is also why the trigger cannot be built as "the player moved onto the zone": there is no
     * movement, only a predicate and a set. Asserted through a manager that has never been asked
     * anything, so the entry can only have come from the platform's own diff.
     */
    @Test
    void aPlayerAlreadyStandingOnTheZoneAtStartupIsAdmitted() {
        this.player.setPollen(1_000.0);
        ZoneIntersectionService fresh = new ZoneIntersectionService();
        HiveManager manager = register(fresh, new HiveZone(WORLD, ON_THE_HIVE));

        // The player has not moved since setUp and the manager was registered a line ago.
        fresh.updateStates();

        assertEquals(Set.of(PLAYER_ID), manager.getPlayersInZone());
        assertEquals(List.of(true), this.hive.notices,
                "the platform's first updateStates() found the player already inside and fired "
                        + "onEnter, so a player who logs in on the hive starts converting without "
                        + "moving");
    }

    /**
     * A player standing away from the zone is never admitted, and the platform tracks that.
     *
     * <p>The predicate's negative case, and the half that a zone with a broken
     * {@code contains} — returning true unconditionally, say — would fail while still producing honey,
     * which is why the assertion is about the platform's set rather than about the money.
     */
    @Test
    void aPlayerStandingAwayFromTheZoneIsNeverAdmitted() {
        this.player.setPollen(1_000.0);
        this.position = OFF_THE_HIVE.copy();
        ZoneIntersectionService fresh = new ZoneIntersectionService();
        HiveManager manager = register(fresh, new HiveZone(WORLD, ON_THE_HIVE));

        for (int i = 0; i < 20; i++) {
            fresh.updateStates();
            tick();
        }

        assertEquals(Set.of(), manager.getPlayersInZone());
        assertEquals(List.of(), this.hive.notices, "so no hive was ever started");
        assertEquals(0, this.production.asked.size(), "and no spin ran, so no honey was paid");
        assertEquals(0.0, this.player.getHoney(), EPSILON);
    }

    /**
     * The trigger is a platform {@link ZoneIntersectionListener}, and that is what makes the
     * platform's tick, diff and quit handler the ones that drive it.
     *
     * <p>Not a tautology: the claim is that the game contributes a predicate and two callbacks and
     * <em>not</em> a tick, a player walk or a quit listener. A manager that implemented the
     * interface by hand — polling Bukkit itself, subscribing to {@code PlayerQuitEvent} — would
     * satisfy a "the hive can be triggered" test and duplicate the platform's work, which is what
     * slices 5, 6 and 9 each had to establish before shipping no production Java.
     */
    @Test
    void theTriggerIsThePlatformsMechanismAndBringsNoTaskOfItsOwn() {
        HiveManager manager = new HiveManager(this.controller, new HiveZone(WORLD, ON_THE_HIVE),
                who -> this.controller.getPlayerPosition(who.getId()));

        assertTrue(manager instanceof ZoneIntersectionListener,
                "the trigger is a ZoneIntersectionListener, so the four-tick tick, the JOIN/LEAVE "
                        + "diff and the quit handler are the platform's and not this game's");
    }

    // ---------------------------------------------------------------- the loop's own arithmetic

    /**
     * The substituted production amount is measured against the shipped catalogue, so it stays a
     * stand-in and not a balance decision.
     *
     * <p>{@code CoreLoopIntegrationTest} makes the same argument for its own fixture. It is repeated
     * here because this class's honey figure is an absolute number, and a stand-in that drifted to a
     * value the configuration would never produce would make that number meaningless with no other
     * test failing.
     */
    @Test
    void theProductionAmountIsTheShippedCatalogueAndNotAConstant() {
        BeeProductionSource shipped = new BeeTypeAmounts(BssTestConfigs.beeTypeConfig());

        assertEquals(60.0, shipped.productionAmount(this.player, 0), EPSILON,
                "a level-1 `basic` in the monolith's beeType.yml is (int)(20 * 3) = 60");
        assertEquals(20.0, this.production.amount,
                "and the fixture's stand-in is deliberately NOT that, so the two can be told apart if "
                        + "the stand-in is ever mistaken for the real source");
    }

    // ---------------------------------------------------------------- the fixture

    /**
     * One platform zone tick followed by one bee tick.
     *
     * <p>The order is the real one: {@code updateStates()} and the bee loop are both Bukkit tasks,
     * and on a live server the zone task is scheduled with delay {@code 0} from {@code preInit()}
     * while the bee loop starts from {@code postInit()}, so the zone is evaluated first.
     *
     * <p>Every intermediate step — the diff, the callbacks, the chain, the spin, the payout — is
     * production code. Two things are not here and both are named rather than approximated: the
     * platform's own four-tick period, which is a scheduling fact and not a behaviour, and
     * {@code ServerBeeEntityController.tick}'s roster reconciliation, which
     * {@code ServerBeeEntityControllerTest} owns. The bee is seeded once here rather than per tick,
     * which is the same simplification {@code CoreLoopIntegrationTest} documents.
     */
    private void tick() {
        this.zones.updateStates();
        if (this.bee.getPosition() == null) {
            this.bee.setPosition(this.controller.getPlayerPosition(PLAYER_ID));
        }
        this.controller.move(PLAYER_ID, 0, this.bee, ServerBeeEntityController.STEP);
    }

    /**
     * Ticks until {@code done}, failing with the loop's state rather than a bare timeout.
     *
     * <p>The state in the message is the whole reason this exists instead of a bare
     * {@code for (int i = 0; i < N; i++)}: a hive that never starts, a bee that never arrives and a
     * zone that never fires all present as "the loop did not get there in N ticks", and only the
     * numbers say which.
     */
    private void runUntil(BooleanSupplier done, int budget, String what) {
        for (int i = 0; i < budget; i++) {
            if (done.getAsBoolean()) {
                return;
            }
            tick();
        }
        assertTrue(done.getAsBoolean(), "the loop never got as far as " + what + ": " + budget
                + " ticks and it had not happened. notices " + this.hive.notices
                + ", spins " + this.production.asked.size()
                + ", bank " + this.player.getPollen() + ", honey " + this.player.getHoney()
                + ", player at " + this.position + ", bee at " + this.bee.getPosition()
                + " targeting " + this.bee.getTarget());
    }

    /**
     * Adds a manager over {@code zone} to {@code target} and returns it.
     *
     * <p>The position seam is the controller's own {@code getPlayerPosition}, so the zone predicate
     * and the bee chain read the player's position from one place and cannot disagree — which is
     * also how the composition root wires it, one method reference for both.
     */
    private HiveManager register(ZoneIntersectionService target, HiveZone zone) {
        HiveManager manager = new HiveManager(this.controller, zone,
                who -> this.controller.getPlayerPosition(who.getId()));
        target.addListener(manager);
        return manager;
    }

    /**
     * Gives {@code Bukkit} a server whose online player is this test's fixture.
     *
     * <p>See the class comment: {@code setServer} is a one-way global and another test class may have
     * installed the server already, so this reconfigures whichever one is present rather than
     * assuming it created it.
     */
    private void installBukkitPlayer() {
        Player bukkit = mock(Player.class);
        when(bukkit.<BeeSwarmPlayer>getBungeePlayer()).thenReturn(this.player);
        when(bukkit.getUniqueId()).thenReturn(PLAYER_ID);

        Server server = Bukkit.getServer();
        if (server == null) {
            server = mock(Server.class);
            when(server.getLogger()).thenReturn(Logger.getLogger("HiveManagerTest"));
            when(server.getName()).thenReturn("HiveManagerTest");
            when(server.getVersion()).thenReturn("test");
            when(server.getBukkitVersion()).thenReturn("test");
            Bukkit.setServer(server);
        }
        Mockito.doReturn(List.of(bukkit)).when(server).getOnlinePlayers();
        when(server.getPlayer(PLAYER_ID)).thenReturn(bukkit);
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
     * A {@link ServerBeeEntityController} whose player position comes from a fixture supplier.
     *
     * <p>Subclassed rather than mocked for the reason {@code ServerBeeEntityControllerTest} gives:
     * {@code getPlayerPosition} is the production implementation and the zone predicate should run
     * it. The supplier is this class's {@link #position}, which the tests mutate to move the player,
     * so "the player is standing on the zone" and "the bee is flying to the player" are the same fact
     * rather than two that can drift.
     */
    private static final class FixtureController extends ServerBeeEntityController {

        private final java.util.function.Supplier<V3> position;

        private FixtureController(java.util.function.Supplier<V3> position) {
            this.position = position;
        }

        @Override
        public V3 getPlayerPosition(UUID playerId) {
            return this.position.get();
        }

    }

    /**
     * The real {@link ServerBeeHiveHandler}, with only {@code notifyClient} replaced.
     *
     * <p>That method is the one place the handler touches Bukkit — it pushes
     * {@code BssChannel.HIVE_CONVERT} to the client — and it is {@code protected} for exactly this
     * reason, the same seam {@code BeeGatherHandler.now()} is. Everything else is the production
     * payout path: the spin, the 720&deg; threshold, the production lookup, the conversion and the
     * drain-to-zero stop.
     *
     * <p>The {@code notices} list is the trigger's own observable: it records every
     * {@code setConverting}, which is the call {@link HiveManager} exists to make and which nothing
     * else in the repository calls. That is why the list is asserted rather than the bee's position
     * — a bee can be mid-flight for many ticks after a start and a stop, and only this says the
     * trigger fired.
     */
    private final class RecordingHive extends ServerBeeHiveHandler {

        private final List<Boolean> notices = new ArrayList<>();

        private RecordingHive(ServerBeeEntityController controller, BeeProductionSource production,
                              Function<UUID, BeeSwarmPlayer> playerLookup) {
            super(controller, index -> SLOT.copy(),
                    new PollenConversionService(controller, TestBridges.recording()), production,
                    playerLookup);
        }

        @Override
        protected void notifyClient(UUID playerId, boolean converting) {
            this.notices.add(converting);
        }

    }

    /**
     * The stand-in for {@code beeType.yml}'s per-bee production, recording what it was asked.
     *
     * <p>Named rather than a lambda because the counter is the claim: a
     * {@code (player, index) -> 20} is indistinguishable from a stub that measures nothing, and the
     * "exactly one spin" assertion is what proves the honey came from the loop and not from a second
     * start. The value is 20 — the monolith's ordinary bee — and
     * {@link #theProductionAmountIsTheShippedCatalogueAndNotAConstant()} measures it against the real
     * catalogue so it stays a stand-in.
     */
    private static final class FixedProduction implements BeeProductionSource {

        private final List<Integer> asked = new ArrayList<>();
        private final double amount = 20.0;

        @Override
        public double productionAmount(BeeSwarmPlayer player, int beeIndex) {
            this.asked.add(beeIndex);
            return this.amount;
        }

    }

}
