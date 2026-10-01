package dev.matswuuu.simulator.beeswarm.entity.mob;

import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.BssEnemyMobDefinition;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The two halves of {@link EnemyMobService} that are arithmetic rather than map reads: where a mob
 * spawns, and how long a player waits for it.
 *
 * <p><b>No Bukkit and no world service.</b> {@code BaseWorld} and {@code WorldPoint} need
 * {@code ru.cristalix.core:bukkit-api}, which this module's test classpath must not carry, so the
 * service is built over the already-resolved map its production constructor reads out of the world —
 * the same seam {@code HiveZone} and {@code WorldHiveSlots} use. <b>The world read itself is therefore
 * compile-checked and unverified at runtime</b>, and that limit is stated rather than papered over:
 * whether the map declares an {@code enemy-mob} point per mob is a property of the map, which is on
 * the map service.
 *
 * <p>The fixture is the <b>shipped</b> catalogue rather than a hand-built one, so the spawn-point
 * lookup is exercised against the six names that actually carry a {@code %1} suffix — the whole
 * reason {@link AbstractMob#getOriginalName()} exists.
 */
class EnemyMobServiceTest {

    private static final String WORLD = "apiary";

    /** {@code cavebear}'s shipped cooldown, in millis: 43200 s. Twelve hours. */
    private static final long CAVE_BEAR_COOLDOWN = 43_200_000L;

    private static final EnemyMobConfiguration CATALOGUE = BssTestConfigs.enemyMobConfig().get();

    /** The point the map declares, for the named mobs. Any coordinate works; the shape is the claim. */
    private static Map<String, EnemyMobService.SpawnPoint> declaredPoints() {
        Map<String, EnemyMobService.SpawnPoint> points = new LinkedHashMap<>();
        for (EnemyMob mob : CATALOGUE.newRoster()) {
            points.put(mob.getOriginalName(),
                    new EnemyMobService.SpawnPoint(WORLD, new V3(100, 64, -200)));
        }
        return points;
    }

    private static EnemyMobService serviceOver(Map<String, EnemyMobService.SpawnPoint> points) {
        return new EnemyMobService(points);
    }

    private static EnemyMob mob(String name) {
        return EnemyMob.from(CATALOGUE.requireByName(name));
    }

    /**
     * A player whose only registered stat is {@code MOB_RESPAWN_TIME}, plus whatever perks the test
     * asks for.
     *
     * <p>A real {@link BeeSwarmPlayer} with a real {@link FlatStat}, not a {@code StatHolder} stub,
     * because {@code SimulatorPlayer.getStatValue} caches its composed value and the cache is part of
     * what is under test. {@link BssTestConfigs#withRealStats(BeeSwarmPlayer)} is deliberately
     * <b>not</b> used: it would install the clamping normaliser and register all 56 declared stats
     * with their shipped defaults, which would put {@code MOB_RESPAWN_TIME} at 0.0 whether or not
     * the test asked for a different value. Registering the one stat explicitly keeps every
     * expectation a statement about this service rather than about {@code stat.yml}.
     */
    private static BeeSwarmPlayer player(double respawnTime, boolean fastRespawn) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());
        FlatStat stat = new FlatStat();
        stat.setName(BeeStatNames.MOB_RESPAWN_TIME);
        stat.setValue(respawnTime);
        player.registerStat(stat);
        if (fastRespawn) {
            // SimulatorPlayer.hasPerk is a name comparison over its own set, and the platform has no
            // public mutator for it, so this is the same route PollenFixtures uses: a subclass that
            // answers the one question the service asks. Nothing else about the player is stubbed.
            return new FastRespawnPlayer(player, respawnTime);
        }
        return player;
    }

    /** A player that holds {@link BssPerk#FAST_MOB_RESPAWN}, for the perk branch. */
    private static final class FastRespawnPlayer extends BeeSwarmPlayer {

        private final double respawnTime;

        private FastRespawnPlayer(BeeSwarmPlayer delegate, double respawnTime) {
            super(delegate.getId());
            this.respawnTime = respawnTime;
            FlatStat stat = new FlatStat();
            stat.setName(BeeStatNames.MOB_RESPAWN_TIME);
            stat.setValue(respawnTime);
            registerStat(stat);
        }

        @Override
        public boolean hasPerk(String perk) {
            return BssPerk.FAST_MOB_RESPAWN.equals(perk);
        }

    }

    // ---------------------------------------------------------------- the point group

    @Test
    void thePointGroupIsTheMonolithsLiteral() {
        assertEquals("enemy-mob", EnemyMobService.POINT_GROUP,
                "the monolith read getUniquePointLocation(new String[]{\"enemy-mob\", name}), so the "
                        + "group is part of the identity of every mob's spawn point");
    }

    /**
     * The lookup is by the <b>stored</b> name, so the {@code %1} has to survive into it.
     *
     * <p>Six of the nine shipped names carry the suffix and the map's point is named after the
     * definition, so looking up {@code spider} instead of {@code spider%1} finds nothing for every
     * mob that is not a boss. That is asserted by looking up one of each: a suffixed name and a
     * name with no suffix at all.
     */
    @Test
    void theLookupIsByTheStoredNameAndNotTheDisplayName() {
        EnemyMobService service = serviceOver(declaredPoints());

        V3 spider = service.getSpawnLocation(mob("spider%1"));
        assertEquals(100.0, spider.getX());
        assertEquals("spider", mob("spider%1").getName(),
                "which is the display name, and is NOT the key - the difference this test is about");
        assertEquals(WORLD, service.getSpawnWorldId(mob("spider%1")));

        // The three bosses carry no suffix, so the two spellings coincide for them and the test
        // would pass on the display name alone if it only used a boss.
        assertEquals(100.0, service.getSpawnLocation(mob("cavebear")).getX());
    }

    /**
     * Every one of the nine resolves, because the fixture declares a point for each — which is the
     * shape a map that has been annotated for mobs would have.
     *
     * <p>The count is asserted so that a definition added to {@code configs/mob.yml} without a
     * matching map annotation is a named failure here rather than a mob that quietly never appears.
     */
    @Test
    void everyShippedMobResolvesAgainstAMapThatDeclaresIt() {
        EnemyMobService service = serviceOver(declaredPoints());

        assertEquals(9, CATALOGUE.getMobs().size());
        for (EnemyMob mob : CATALOGUE.newRoster()) {
            assertEquals(100.0, service.getSpawnLocation(mob).getX(),
                    "no spawn point for " + mob.getOriginalName());
        }
    }

    /**
     * A mob the map does not declare answers {@code null} rather than throwing, and the empty case is
     * the documented one: a map with no {@code enemy-mob} point at all logs one warning and registers
     * nothing.
     *
     * <p>The alternative — {@code requireLocation("enemy-mob/<name>")}, which is what the platform
     * offers — throws {@code IllegalStateException}, and this class is constructed inside
     * {@code registerBeans()} before {@code postInit()} has started the bee tick. A map annotation
     * must not take the plugin down.
     */
    @Test
    void anUndeclaredMobIsAbsentRatherThanFatal() {
        EnemyMobService service = serviceOver(Map.of());

        assertNull(service.getSpawnLocation(mob("spider%1")));
        assertNull(service.getSpawnWorldId(mob("spider%1")));
        assertTrue(service.declaredSpawnPoints().isEmpty());
    }

    /**
     * The answer is a copy, not the stored vector.
     *
     * <p>The stored {@link V3} goes straight into a bee's target by way of the mob-entity wave, and
     * {@code V3} is mutable; handing back the shared instance would let one bee's target overwrite
     * another's. {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots#position(int)} and
     * {@code HiveSlotSource} make the same demand.
     */
    @Test
    void theAnswerIsAFreshVectorEachCall() {
        EnemyMobService service = serviceOver(declaredPoints());

        V3 first = service.getSpawnLocation(mob("spider%1"));
        V3 second = service.getSpawnLocation(mob("spider%1"));

        assertNotSame(first, second);
        assertEquals(first.getX(), second.getX());
    }

    // ---------------------------------------------------------------- the respawn cooldown

    /**
     * {@code (long) (mob.getRespawnCooldown() * (1 - respawnTime))}, with no perk.
     *
     * <p>Three points, and the middle one is the trap this whole method exists to avoid:
     *
     * <ul>
     *   <li><b>{@code 0.0} is the full cooldown</b>, which is the shipped default and the reason the
     *       stat is read bare. Applying {@code 1 + value} would double every cooldown on a server
     *       where nobody bought the stat.</li>
     *   <li><b>A value is a fraction removed, not a rate applied.</b> {@code 0.5} halves the wait;
     *       it does not take 150% of it.</li>
     *   <li><b>There is no clamp at zero.</b> A value above 1 makes the product negative and the cast
     *       answers a negative cooldown, which every {@code deathTime < now - cooldown} comparison
     *       reads as "due long ago". {@code configs/stat-monolith.yml} caps this stat at
     *       {@code maxValue: 1000.0}, so it is reachable in principle. The monolith's arithmetic and
     *       this port's are the same; a clamp is a balance decision and belongs to whoever owns the
     *       balance.</li>
     * </ul>
     */
    @Test
    void theCooldownIsTheBaseScaledByOneMinusTheStat() {
        EnemyMobService service = serviceOver(Map.of());
        EnemyMob cavebear = mob("cavebear");

        assertEquals(CAVE_BEAR_COOLDOWN, service.respawnCooldown(player(0.0, false), cavebear),
                "the shipped default of 0.0 is the FULL cooldown, so the stat is read bare");
        assertEquals(CAVE_BEAR_COOLDOWN / 2, service.respawnCooldown(player(0.5, false), cavebear),
                "0.5 removes half the wait; it does not add half");
        assertEquals(0L, service.respawnCooldown(player(1.0, false), cavebear),
                "1.0 removes all of it, which is a mob that is always available");
    }

    /**
     * The perk's {@code +0.15F}, and that it <b>composes</b> with the stat rather than replacing it.
     *
     * <p>It is a constant in Java and not a granted stat, because the platform's
     * {@code PerkDefinition} has no stat at all — the same argument
     * {@link BssPerk#DOUBLE_POLLEN_MULTIPLIER} makes. With no stat, the perk is worth 0.15 exactly.
     *
     * <p><b>The three numbers below are the platform's, and two of them are not what a double
     * calculation gives.</b> {@code getStatValue} answers a {@link
     * dev.matswuuu.simulator.number.BigNumber}, and its {@code toDouble()} is a decimal round trip:
     * {@code new BigNumber(0.3).toDouble()} is {@code 0.30000000000000004}, one ULP above the double
     * literal. Adding the perk's 0.15 gives {@code 0.45000000000000007} where pure double arithmetic
     * gives {@code 0.44999999999999996} — on opposite sides of the truncation, so the cooldown
     * differs by one millisecond. The monolith's own {@code StatMap.getValue} returned a {@code
     * double}, so its arithmetic was pure double and it got 23760000.
     *
     * <p>A one-millisecond difference on a twelve-hour cooldown is not a balance change and is not
     * worth chasing, but it is worth writing down: it means a "pure double" reimplementation of this
     * method would be off by a millisecond and a test written against the pure-double answer would
     * fail here. {@code 0.25} is the case where the two agree exactly, and it is in the test for
     * exactly that reason.
     */
    @Test
    void theFastRespawnPerkAddsFifteenHundredthsOnTopOfTheStat() {
        assertEquals(0.15, EnemyMobService.FAST_RESPAWN_BONUS, 0.0,
                "the monolith's `respawnTime += 0.15F`, and a float cannot be faked into a different "
                        + "number without changing every cooldown it touches");
        assertEquals("fast-mob-respawn-perk", BssPerk.FAST_MOB_RESPAWN,
                "a bare literal in the monolith's GamePlayerUtil and a BssPerk constant here");

        EnemyMobService service = serviceOver(Map.of());
        EnemyMob cavebear = mob("cavebear");

        // No stat, just the perk: 0.15 is exact and the product is.
        assertEquals(36_720_000L, service.respawnCooldown(player(0.0, true), cavebear),
                "the perk alone removes 15% of 43200000");
        // 0.25 + 0.15 == 0.4 exactly, so this one agrees with a pure-double implementation too.
        assertEquals(25_920_000L, service.respawnCooldown(player(0.25, true), cavebear),
                "and it stacks with the stat rather than replacing it");
        // 0.3 + 0.15 is 0.45000000000000007 through BigNumber and 0.44999999999999996 in pure
        // double, which straddles the truncation. One millisecond, and pinned.
        assertEquals(23_759_999L, service.respawnCooldown(player(0.3, true), cavebear),
                "BigNumber.toDouble(0.3) is 0.30000000000000004, one ULP high, and the product "
                        + "truncates one lower than the pure-double answer of 23760000");
        assertEquals(CAVE_BEAR_COOLDOWN, service.respawnCooldown(player(0.0, false), cavebear),
                "and the no-perk branch is untouched by any of it");
    }

    /**
     * The no-clamp claim, with a number rather than an adjective.
     *
     * <p>A {@code MOB_RESPAWN_TIME} of {@code 1.0} plus the perk is {@code 1.15}, so
     * {@code (long) (43200000 * (1 - 1.15))} is negative. Every
     * {@code deathTime < now - cooldown} comparison answers such a value as "due long ago", so the
     * mob is permanently available. {@code configs/stat-monolith.yml} caps this stat at
     * {@code maxValue: 1000.0} and the perk is unconditional, so it is reachable in principle; the
     * monolith's arithmetic and this port's are the same and neither clamps. A clamp is a balance
     * decision and belongs to whoever owns the balance.
     */
    @Test
    void aStatOfOneWithThePerkMakesTheCooldownNegativeAndIsNotClamped() {
        EnemyMobService service = serviceOver(Map.of());
        EnemyMob cavebear = mob("cavebear");

        assertEquals(0L, service.respawnCooldown(player(1.0, false), cavebear),
                "1.0 with no perk removes exactly all of it");
        assertEquals(-6_479_999L, service.respawnCooldown(player(1.0, true), cavebear),
                "1.0 plus the perk is 1.15, so the product is negative and the cast keeps the sign. "
                        + "There is deliberately no Math.max(0, ...) here - see the javadoc");
    }

    /**
     * {@code deathTime + respawnCooldown}, and the never-died case is the epoch.
     *
     * <p>{@code deathTime == 0} makes the deadline 0 + cooldown, not "now" — which is why the
     * monolith's spawn task asks about a mob only when it is {@code !alive}, and a never-died mob is
     * due immediately. Stated here so that a future caller does not read the 0 as a sentinel meaning
     * "no deadline".
     */
    @Test
    void theDeadlineIsTheDeathClockPlusTheCooldown() {
        EnemyMobService service = serviceOver(Map.of());
        EnemyMob cavebear = mob("cavebear");
        BeeSwarmPlayer owner = player(0.0, false);

        assertEquals(CAVE_BEAR_COOLDOWN, service.respawnDeadline(cavebear, owner),
                "a mob that has never died has deathTime 0, so its deadline is its own cooldown");

        cavebear.setDeathTime(1_700_000_000_000L);
        assertEquals(1_700_000_000_000L + CAVE_BEAR_COOLDOWN,
                service.respawnDeadline(cavebear, owner));
    }

    /**
     * The stat is a real, required one, and it is read by name rather than by a constant that could
     * drift from {@code simulator.stat}.
     *
     * <p>Without the {@code registerStat} above, {@code getStatValue} throws from inside this
     * method — which the bee tick would catch in {@code SafeScheduler.guard} and turn into "every
     * other bee and every other player was skipped". {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames#allRequired()}
     * is what turns that into a boot failure instead.
     */
    @Test
    void theCooldownReadsTheStatThatAllRequiredPins() {
        assertEquals("MOB_RESPAWN_TIME", BeeStatNames.MOB_RESPAWN_TIME);
        assertTrue(BeeStatNames.allRequired().contains(BeeStatNames.MOB_RESPAWN_TIME),
                "declared in simulator.stat already, but not *required* until this slice - and an "
                        + "unrequired name is one a regenerated stat-monolith.yml can lose");

        BssEnemyMobDefinition definition = CATALOGUE.requireByName("cavebear");
        assertEquals(43_200, definition.getRespawnCooldown(),
                "seconds in the config, which is what makes the *1000 in EnemyMob.from load-bearing");
    }

}
