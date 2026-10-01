package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The proof that an effect on this platform is real: <b>it applies, it expires on its own
 * wall-clock duration, and removing it restores the base value</b>.
 *
 * <h2>Every assertion runs against a real {@link BeeSwarmPlayer} with real registered stats</h2>
 *
 * <p>{@code BssTestConfigs.withRealStats} is not boilerplate. {@code SimulatorPlayer}'s default
 * {@code StatNormalizer} is {@code (stat, _) -> new BigNumber(stat.getValue())} — it takes the
 * <b>base</b> stat's value and discards the composed {@code result} — so on a player that never had
 * {@code StatService.registerStats} called, every provider bonus reads as exactly zero and this
 * whole class would pass while asserting nothing.
 *
 * <h2>The clock is the seam, and it is stated rather than hidden</h2>
 *
 * <p>{@link BssEffectService} takes a {@code LongSupplier}. The monolith read
 * {@code System.currentTimeMillis()} from inside {@code EffectContainer.resetTime()} and
 * {@code isEnded()}, so a 900-second effect could only be proved by waiting 900 seconds — or, in
 * practice, not proved at all. Here {@link #clock} is an {@link AtomicLong} and
 * {@link #advance(long)} moves it, which is what lets
 * {@link #anEffectExpiresOnItsOwnWallClockDuration()} assert the thing without a
 * {@code Thread.sleep}. Production passes {@code System::currentTimeMillis}, and
 * {@link BssEffectContainer} takes the instant as a parameter — see that class for why the clock is
 * deliberately <em>not</em> on the player's effect map.
 *
 * <h2>Values go through {@link #value}, never {@code assertEquals} on a {@code BigNumber}</h2>
 *
 * <p>{@code BigNumber} has <b>no {@code equals(Object)}</b> — {@code javap} on the resolved
 * {@code dev.matswuuu.simulator:commons} jar shows neither {@code equals} nor {@code hashCode}
 * among its declared methods — so {@code assertEquals(expected, actual)} on two of them is an
 * identity check, and three slices in this project have been caught by it. {@code toDouble()} is also
 * the answer to a second trap: {@code getStatValue} hands back the <b>cached</b> {@code BigNumber}
 * and {@code BigNumber}'s arithmetic mutates its receiver, so an in-place multiply on a read corrupts
 * the player's stat cache for the session.
 */
class BssEffectServiceTest {

    private static final UUID PLAYER_ID = new UUID(33, 3);
    private static final double EPSILON = 1e-9;

    /**
     * The instant the whole class pretends it is. Any value works; a round one makes the arithmetic
     * in the assertions readable.
     */
    private static final long T0 = 1_700_000_000_000L;

    private final AtomicLong clock = new AtomicLong(T0);

    private final List<BeeSwarmPlayer> online = new ArrayList<>();

    private StatService statService;
    private BssEffectService service;

    @BeforeEach
    void wire() {
        statService = BssTestConfigs.statService();
        service = new BssEffectService(statService, clock::get, () -> online);
    }

    private BeeSwarmPlayer player() {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        online.add(player);
        return player;
    }

    private void advance(long millis) {
        clock.addAndGet(millis);
    }

    /** The player's composed value for {@code statName}. See the class comment on why. */
    private double value(BeeSwarmPlayer player, String statName) {
        return player.getStatValue(statName).toDouble();
    }

    /**
     * A {@link BssStackableEffect} granting {@code amount} of {@link BeeStatNames#POLLEN} for
     * {@code seconds}.
     *
     * <p>POLLEN because {@code stat.yml} declares it {@code type: flat} with {@code defaultValue:
     * 1.0}, {@code minValue: 0.0} and {@code maxValue: 1000.0} — so the composed values below stay
     * inside the clamp {@code StatService}'s normaliser applies and the assertion is about the
     * effect rather than about the clamp.
     */
    private static BssStackableEffect pollenBoost(double amount, double seconds) {
        BssStackableEffect effect = new BssStackableEffect();
        effect.setEffectId("test-pollen-boost");
        effect.setDurationSeconds(seconds);
        FlatStat buff = new FlatStat();
        buff.setName(BeeStatNames.POLLEN);
        buff.setValue(amount);
        effect.getBuffs().put(buff.getName(), buff);
        return effect;
    }

    // ------------------------------------------------------------------ it applies

    /**
     * The load-bearing one. An effect's buff reaches {@code getStatValue} through
     * {@code BeeSwarmPlayer}'s single effect {@code StatProvider} and the platform's own merge, with
     * nothing else in the way.
     */
    @Test
    void anEffectAppliesToThePlayersStatValue() {
        BeeSwarmPlayer player = player();
        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON,
                "simulator.stat declares POLLEN defaultValue 1.0, read BEFORE the effect so the "
                        + "memoised value is dropped rather than reused");

        assertTrue(service.start(player, pollenBoost(0.5, 30).toContainer()));

        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON,
                "base 1.0 plus the +0.5 FlatStat buff. The provider is the one registered in "
                        + "BeeSwarmPlayer's constructor, and getStatValue's own canMerge accepted "
                        + "the class.");
    }

    /**
     * Without the invalidation on {@code start} this fails, and it is why
     * {@link BssEffectService#start} drops the cache <em>after</em> the put: {@code getStatValue}
     * memoises, and a provider that changes without the provider set changing needs the memo dropped
     * by hand. The same obligation {@code BssEquipment} records for equipping.
     */
    @Test
    void aSecondReadOfTheSameStatSeesTheEffectWithoutAManualInvalidate() {
        BeeSwarmPlayer player = player();
        // Warm the cache with the bare value. Nothing invalidates it but the service.
        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON);

        service.start(player, pollenBoost(0.5, 30).toContainer());

        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON,
                "the value was already cached at 1.0, so only BssEffectService.start's "
                        + "invalidateStatCache() can have produced this");
    }

    // ------------------------------------------------------------------ it expires

    /**
     * The brief's middle clause, on its own: the effect ends because the wall clock passed, with no
     * stop call anywhere in the test.
     */
    @Test
    void anEffectExpiresOnItsOwnWallClockDuration() {
        BeeSwarmPlayer player = player();
        service.start(player, pollenBoost(0.5, 30).toContainer());
        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON);

        advance(29_000L);
        assertEquals(0, service.expireEnded(player), "29s into a 30s effect it must not expire");
        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON,
                "and it must still be contributing");

        advance(1_000L);
        assertEquals(1, service.expireEnded(player),
                "the monolith's test was `System.currentTimeMillis() >= end`, so the 30th second "
                        + "already ends it");
        assertTrue(player.getEffects().isEmpty(), "the container left the map");
    }

    /**
     * The brief's last clause: the base value comes back, with nothing subtracted from it by hand.
     * An effect that wrote into the player's own stat object — the monolith's {@code StatUtil.merge}
     * — could never pass this, which is the whole reason the port uses a provider.
     */
    @Test
    void removingAnEffectRestoresTheBaseValue() {
        BeeSwarmPlayer player = player();
        BssEffectContainer container = pollenBoost(0.5, 30).toContainer();
        service.start(player, container);
        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON);

        assertTrue(service.stop(player, container));

        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON,
                "simulator.stat's default, reached again by omission rather than by an explicit "
                        + "write");
    }

    /**
     * The scheduled form, driven through {@link SafeScheduler#guard} — so this also puts the guard
     * on the one task whose silent death would be this project's signature failure.
     */
    @Test
    void theExpirySweepReachesEveryOnlinePlayer() {
        BeeSwarmPlayer first = player();
        BeeSwarmPlayer second = player();
        service.start(first, pollenBoost(0.5, 30).toContainer());
        service.start(second, pollenBoost(0.25, 30).toContainer());
        assertEquals(1.5, value(first, BeeStatNames.POLLEN), EPSILON);
        assertEquals(1.25, value(second, BeeStatNames.POLLEN), EPSILON);

        advance(30_000L);
        SafeScheduler.guard(service::expireAllOnline, BssEffectService.TASK_NAME).run();

        assertTrue(first.getEffects().isEmpty());
        assertTrue(second.getEffects().isEmpty());
        assertEquals(1.0, value(first, BeeStatNames.POLLEN), EPSILON);
        assertEquals(1.0, value(second, BeeStatNames.POLLEN), EPSILON);
    }

    /**
     * The other half of the guard's job, and the reason an unguarded task would be fatal: a throw
     * inside one call must not cost the task its life.
     *
     * <p>Simulated with a player supplier that throws on its first call, because that is the shape
     * a real failure has — the composition root's supplier walks Bukkit's online players, and that is
     * Bukkit API which throws off the main thread. {@link BssEffectService#expireAllOnline}
     * deliberately does <b>not</b> catch, so the guard is the only thing between the throw and a
     * permanently cancelled Bukkit task, and the second call is what proves the task survived.
     */
    @Test
    void aThrowInsideTheSweepDoesNotKillTheTask() {
        BeeSwarmPlayer player = player();
        service.start(player, pollenBoost(0.5, 30).toContainer());
        advance(30_000L);

        int[] calls = {0};
        BssEffectService flaky = new BssEffectService(statService, clock::get, () -> {
            if (calls[0]++ == 0) {
                throw new IllegalStateException("simulated: Bukkit API off the main thread");
            }
            return online;
        });
        Runnable sweep = SafeScheduler.guard(flaky::expireAllOnline, BssEffectService.TASK_NAME);

        assertDoesNotThrow(sweep::run, "the guard swallows and logs");
        assertFalse(player.getEffects().isEmpty(),
                "the first call threw before expiring anything, so the effect is still running");

        sweep.run();
        assertTrue(player.getEffects().isEmpty(),
                "the SECOND call still runs. A Bukkit repeating task that threw once would have been "
                        + "cancelled permanently and this would never be reached.");
    }

    // ------------------------------------------------------------------ stacking

    /**
     * The monolith's {@code event.setCancelled(maxAmount != -1 && effects.size() >= maxAmount)}.
     * The bears declare {@code maxAmount: 1} and so do not stack; the bomb abilities declare
     * {@code 10}.
     */
    @Test
    void aStackCapRefusesTheNextStart() {
        BeeSwarmPlayer player = player();
        BssStackableEffect capped = pollenBoost(0.5, 30);
        capped.setMaxAmount(2);

        assertTrue(service.start(player, capped.toContainer()));
        assertTrue(service.start(player, capped.toContainer()));
        assertFalse(service.start(player, capped.toContainer()),
                "two of two already running: the monolith's expression, refused");
        assertEquals(2, player.getEffects().size());
        assertEquals(2.0, value(player, BeeStatNames.POLLEN), EPSILON,
                "base 1.0 plus two +0.5 stacks. Two stacks are what make the cap observable.");
    }

    /** {@code -1} is the monolith's {@code FieldEffect.getMaxAmount()} answer for "no cap". */
    @Test
    void anUnboundedEffectStacksForever() {
        BeeSwarmPlayer player = player();
        BssStackableEffect unbounded = pollenBoost(0.5, 30);
        assertEquals(BssEffect.UNBOUNDED, unbounded.getMaxAmount(), "the base default is -1");
        for (int i = 0; i < 5; i++) {
            assertTrue(service.start(player, unbounded.toContainer()));
        }
        assertEquals(5, player.getEffects().size());
    }

    /**
     * {@code soul-reaper.yml} declares no {@code maxAmount}, so {@code AbstractBoostAbility}'s
     * {@code int} default of {@code 0} reaches the effect and the monolith's expression refuses the
     * first start. Preserved, not "fixed" — see {@link BssAbilityEffect}'s class comment.
     */
    @Test
    void aZeroCapRefusesEvenTheFirstStart() {
        BeeSwarmPlayer player = player();
        BssStackableEffect zeroCap = pollenBoost(0.5, 30);
        zeroCap.setMaxAmount(0);

        assertFalse(service.start(player, zeroCap.toContainer()),
                "maxAmount 0 is not UNBOUNDED, and 0 >= 0 is true: the monolith's arithmetic "
                        + "answers 'already full' for an empty stack");
        assertTrue(player.getEffects().isEmpty());
    }

    // ------------------------------------------------------------------ restoring duration

    /**
     * The monolith's {@code getSimilarContainers(user, texture)} + {@code resetTime()} loop: an
     * ability effect is the only thing in the monolith with {@code isRestoringDuration() == true},
     * so this is the ability behaviour and nothing else has it.
     *
     * <p>The observable consequence is the interesting half and it is asserted here rather than the
     * arithmetic: the <b>original</b> end time passes and the effect is still running.
     */
    @Test
    void aRestoringDurationEffectRefreshesWhatIsAlreadyRunning() {
        BeeSwarmPlayer player = player();
        BssStackableEffect restoring = pollenBoost(0.5, 30);
        restoring.setRestoringDuration(true);

        service.start(player, restoring.toContainer());
        advance(20_000L);
        service.start(player, restoring.toContainer());

        advance(10_000L);
        assertEquals(0, service.expireEnded(player),
                "the clock is now T0+30s, which is where the FIRST container ended on its own. It "
                        + "was refreshed to T0+50s by the second start, so it is still running.");
        assertEquals(2.0, value(player, BeeStatNames.POLLEN), EPSILON,
                "and both stacks are still contributing");

        advance(20_000L);
        assertEquals(2, service.expireEnded(player), "T0+50s is the refreshed end");
        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON);
    }

    /**
     * The other half of the same flag, asserted so the test above cannot pass by accident: without
     * it, a second press starts an independent effect and the first one dies at its own end.
     */
    @Test
    void aPlainEffectDoesNotRefreshWhatIsAlreadyRunning() {
        BeeSwarmPlayer player = player();
        BssStackableEffect plain = pollenBoost(0.5, 30);
        assertFalse(plain.isRestoringDuration(),
                "isRestoringDuration defaults to false, which is the monolith's Effect default and "
                        + "the answer for every non-ability effect");

        service.start(player, plain.toContainer());
        advance(20_000L);
        service.start(player, plain.toContainer());
        advance(10_000L);

        assertEquals(1, service.expireEnded(player),
                "T0+30s is the first container's own end, and nothing refreshed it");
        assertEquals(1, player.getEffects().size());
        assertEquals(1.5, value(player, BeeStatNames.POLLEN), EPSILON,
                "one stack of two left, which is why the count matters and not only the expiry");
    }

    /**
     * The refresh matches on <b>texture</b>, not on effect id. This is why the field says what it
     * says: all of {@code dice-boost}'s containers share one id but carry {@code field + "_field"}
     * textures.
     */
    @Test
    void theRefreshMatchesOnTextureAndNotOnEffectId() {
        BeeSwarmPlayer player = player();
        BssStackableEffect one = pollenBoost(0.5, 30);
        one.setRestoringDuration(true);
        one.setTexture("one");
        BssStackableEffect two = pollenBoost(0.5, 30);
        two.setRestoringDuration(true);
        two.setTexture("two");

        BssEffectContainer first = one.toContainer();
        BssEffectContainer other = two.toContainer();
        service.start(player, first);
        service.start(player, other);
        assertEquals(2, player.getEffects().size(), "both share one effectId");

        advance(20_000L);
        service.start(player, one.toContainer());

        assertEquals(T0 + 50_000L, first.getEnd(), "same texture: refreshed");
        assertEquals(T0 + 30_000L, other.getEnd(),
                "same effectId, different texture: NOT refreshed, which is the field-effect case — a "
                        + "second dice on the sunflower field must not extend the clover's");
    }

    // ------------------------------------------------------------------ enrichment

    /**
     * The brief's enrichment rule, in the direction this port takes it: the effect's buffs are
     * <b>copied</b> and the copies are enriched, so the stat a stat screen renders has a name. An
     * un-enriched stat renders as the literal string {@code "null +800"}.
     */
    @Test
    void startingAnEffectEnrichesItsBuffs() {
        BeeSwarmPlayer player = player();
        BssEffectContainer container = pollenBoost(0.5, 30).toContainer();
        assertNull(container.getBuffs().get(BeeStatNames.POLLEN).getDisplayName(),
                "a fresh container's stat is un-enriched, which is what makes the next assertion "
                        + "about enrichment rather than about a default");

        service.start(player, container);

        Stat buff = container.getBuffs().get(BeeStatNames.POLLEN);
        assertNotNull(buff.getDisplayName(), "StatService.enrich wrote the declared displayName");
        assertEquals(statService.requireStatDefinition(BeeStatNames.POLLEN).getDisplayName(),
                buff.getDisplayName());
        assertNotNull(buff.getTextureDisplay());
    }

    /**
     * The ownership half of the same rule, and the reason enrichment is safe at all: the container's
     * stat is a {@code Stat.copy()}, so the ability definition every other player reads from is not
     * the object the first player's effect enriched.
     */
    @Test
    void theContainerOwnsItsStatsAndNotTheDefinition() {
        BssStackableEffect definition = pollenBoost(0.5, 30);
        Stat definitionStat = definition.getBuffs().get(BeeStatNames.POLLEN);

        BeeSwarmPlayer player = player();
        BssEffectContainer container = definition.toContainer();
        service.start(player, container);

        assertNotSame(definitionStat, container.getBuffs().get(BeeStatNames.POLLEN),
                "toContainer() copies, so start()'s enrichment cannot reach the definition");
        assertNull(definitionStat.getDisplayName(),
                "and it did not: the definition is still un-enriched, which is what a second player's "
                        + "effect has to copy from without inheriting anything");
    }

    // ------------------------------------------------------------------ the whole lifecycle

    /**
     * The three clauses in one story, so a reader can see the shape rather than three isolated
     * assertions: apply, wait out the wall clock, get the base value back — through the same sweep
     * production runs.
     */
    @Test
    void theWholeLifecycleInOnePass() {
        BeeSwarmPlayer player = player();
        BssStackableEffect abilityStyle = pollenBoost(0.75, 900);

        service.start(player, abilityStyle.toContainer());
        assertEquals(1.75, value(player, BeeStatNames.POLLEN), EPSILON, "1. it applies");

        advance(899_000L);
        assertEquals(0, service.expireEnded(player));
        assertEquals(1.75, value(player, BeeStatNames.POLLEN), EPSILON);

        advance(1_000L);
        assertEquals(1, service.expireEnded(player), "2. it expires on its own wall clock");

        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON,
                "3. the base value is back, with nothing subtracted from it by hand");
        assertTrue(player.getEffects().isEmpty());
    }

    // ------------------------------------------------------------------ refusals

    /** A container with no id cannot be keyed, and the failure names the builder that would fix it. */
    @Test
    void anEffectWithNoIdIsRefusedByName() {
        BeeSwarmPlayer player = player();
        BssEffectContainer container = pollenBoost(0.5, 30).toContainer();
        container.setEffectId(null);

        NullPointerException thrown =
                assertThrows(NullPointerException.class, () -> service.start(player, container));
        assertTrue(thrown.getMessage().contains("effectId"),
                "the message has to say which field and which builder: " + thrown.getMessage());
        assertTrue(player.getEffects().isEmpty());
    }

    /** Constructor arguments the service cannot work without are required, not defaulted. */
    @Test
    void theServiceRefusesToBeBuiltWithoutItsStatServiceClockOrPlayerSource() {
        assertThrows(NullPointerException.class,
                () -> new BssEffectService(null, clock::get, () -> online));
        assertThrows(NullPointerException.class,
                () -> new BssEffectService(statService, null, () -> online));
        assertThrows(NullPointerException.class,
                () -> new BssEffectService(statService, clock::get, null));
    }

    /** Stopping something that is not running changes nothing, and says so. */
    @Test
    void stoppingAnEffectThatIsNotRunningChangesNothing() {
        BeeSwarmPlayer player = player();
        BssEffectContainer container = pollenBoost(0.5, 30).toContainer();

        assertFalse(service.stop(player, container), "it was never started");
        assertEquals(1.0, value(player, BeeStatNames.POLLEN), EPSILON);

        service.start(player, container);
        assertTrue(service.stop(player, container));
        assertFalse(service.stop(player, container), "and not twice");
    }

    /** {@code stopAll} is the monolith's "stop every container of this id before starting again". */
    @Test
    void stopAllClearsEveryStackOfOneEffectId() {
        BeeSwarmPlayer player = player();
        BssStackableEffect effect = pollenBoost(0.5, 30);
        service.start(player, effect.toContainer());
        service.start(player, effect.toContainer());
        BssStackableEffect other = pollenBoost(0.25, 30);
        other.setEffectId("test-other-boost");
        service.start(player, other.toContainer());
        assertEquals(3, player.getEffects().size());

        assertEquals(2, service.stopAll(player, effect.getEffectId()));
        assertEquals(1, player.getEffects().size(), "the other effect id is untouched");
        assertEquals(1.25, value(player, BeeStatNames.POLLEN), EPSILON);
        assertEquals(0, service.stopAll(player, effect.getEffectId()), "and nothing the second time");
    }
}