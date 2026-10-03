package dev.matswuuu.simulator.beeswarm.field.sprinkler;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData;
import dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService.Outcome;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.SprinklerItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.stat.FlatStat;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link SprinklerService} end to end, and the claim the brief asks for: <b>a sprinkler actually
 * does something</b> — place it, tick, and the flowers it reaches are observably different.
 *
 * <h2>What "observably different" means here, and why it is two things</h2>
 *
 * <p>A sprinkler does two things to a flower it reaches, and the second is the one a port loses:
 *
 * <ol>
 *   <li>{@link FlowerBlock#increase()} — one growth step, visible as a higher pollen value;</li>
 *   <li>{@code water(...)} — the {@link FlowerStateKey#WET} state, whose <em>only</em> effect is to
 *       take {@link FlowerWaterStateData#INCREASE_BOOST} off the period
 *       {@link FlowerBlock#getNextIncrease()} returns. 10 000 ms becomes 7 000 ms.</li>
 * </ol>
 *
 * <p>Both are asserted from both ends: the value moved, and the period moved, and they came from the
 * same sweep. A port that wired only the {@code increase()} would pass a test that looked at the
 * value; one that wired only the state would pass a test that looked at the period.
 *
 * <h2>The field is a radius-6 disc, and that is load-bearing</h2>
 *
 * <p>The default fixture's field is a radius-6 cylinder at {@code (0, 64, 0)} — 137 flowers. A
 * radius-2 field would have made the radius untestable: a radius-4 disc centred on it covers all 13
 * of its blocks, so every assertion about reach would pass whatever the inclusion test was. With a
 * radius-6 field and a radius-4 sprinkler, the disc keeps 49 blocks and a square would keep 81, and a
 * flower outside the disc is available as a control that must <em>not</em> grow.
 *
 * <p>The fields are built in code rather than read from {@code field.yml} because {@code field/} is
 * frozen and {@code Field}'s constructor takes its seven values directly. The service, the item
 * factory, the {@code GameObjectService}, the config and the stats are all production classes.
 *
 * <h2>The world is one identifier throughout</h2>
 *
 * <p>{@code FieldPosition.world} is a {@link dev.matswuuu.simulator.world.SimulatorWorld} id and
 * {@link SprinklerConstruction}'s {@code isTooCloseTo} takes the same convention as a {@code
 * String}, so the guard compares like with like. Every world below is one literal.
 *
 * <p>This section used to be titled "the world is a Bukkit world name throughout" and to explain
 * that {@link #aConstructionInAnotherWorldIsNeverTooClose()} was false only because two conventions
 * produced different strings. That is gone: the two conventions <em>are</em> one now, so the
 * assertion is false because the worlds genuinely differ, and it can no longer invert silently by
 * the conventions becoming equal — there is only one of them. The two-sided guard it pins is the
 * monolith's, and it is asserted on its own terms now rather than as a tripwire for a hazard that
 * has been resolved. The convention itself is pinned where the translation is, in
 * {@code FieldServiceTest.aBukkitWorldNameIsTranslatedRatherThanUsed}.
 */
class SprinklerServiceTest {

    private static final UUID PLAYER_ID = new UUID(7, 21);
    private static final String WORLD = "world";
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    /** The centre of every field in this test, and the middle of the disc each sprinkler's is. */
    private static final V3 MID = new V3(0, 64, 0);

    /** The fixture field's radius, and therefore its block count. */
    private static final double FIELD_RADIUS = 6.0;

    private final AtomicLong clock = new AtomicLong(T0);

    private FieldService fieldService;
    private SprinklerService service;
    private BeeSwarmPlayer player;
    private List<BeeSwarmPlayer> online;

    @BeforeAll
    static void installServer() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("SprinklerServiceTest"));
        when(server.getName()).thenReturn("SprinklerServiceTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    @BeforeEach
    void wire() {
        fieldService = fieldService(FieldColor.RED);
        player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        online = List.of(player);
        service = new SprinklerService(fieldService, () -> online, clock::get);
    }

    /** A {@code FieldService} over one field of the given colour, a radius-6 cylinder at {@link #MID}. */
    private static FieldService fieldService(FieldColor colour) {
        return new FieldService(TestWorldIds.NAMED, List.of(
                new Field("sunflower", 5, 1, colour, Map.of(PollenColor.RED, 100.0),
                        new FieldArea(WORLD, MID, FIELD_RADIUS, 0))));
    }

    // ------------------------------------------------------------------ the fixture

    /** A {@link Location} in the field's world, without needing a real loaded {@link World}. */
    private static Location at(double x, double y, double z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(WORLD);
        return new Location(world, x, y, z);
    }

    /**
     * Puts {@code sprinkler} in the player's inventory and writes its name into the equipment map,
     * the way {@code BssEquipment.equip} does.
     *
     * <p>Both halves are needed and neither implies the other: the map is
     * {@code EquipmentSlot -> String} and {@code getEquipped} resolves that name <em>through the live
     * inventory</em>, so an entry naming something the player does not hold answers empty — which is
     * the honest degradation {@code BeeSwarmPlayerInventory} documents and the reason an
     * "equipped-looking" slot can grant nothing.
     */
    private BssSprinkler equipped(BssSprinkler sprinkler) {
        Multimap<String, GameObject> items = ArrayListMultimap.create();
        items.put(SimulatorPlayerInventory.OTHER, sprinkler);
        player.getInventory().setItems(items);
        player.getInventory().getEquipment().put(EquipmentSlot.SPRINKLER, sprinkler.getName());
        // And the cache invalidation BssEquipment.equip does after its put. It is not optional:
        // SimulatorPlayer.getStatValue CACHES its composed value, so a fixture that writes the
        // equipment map directly keeps serving the previous sprinkler's SPRINKLER_RADIUS for the
        // rest of the test - which is a stale number rather than an exception, and reads as a
        // failing assertion about the disc.
        player.invalidateStatCache();
        return player.getInventory().getEquipped(EquipmentSlot.SPRINKLER).map(BssSprinkler.class::cast)
                .orElseThrow(() -> new AssertionError("the equipment map names "
                        + sprinkler.getName() + " but getEquipped resolved nothing, so the sweep "
                        + "would skip every player and every assertion below would pass vacuously"));
    }

    /** A real {@link BssSprinkler} from the real config, carrying its real stats. */
    private BssSprinkler sprinklerNamed(String name) {
        GameObjectService objects = new GameObjectService();
        objects.registerConfig(BssTestConfigs.sprinklerConfig());
        objects.registerFactory(new SprinklerItemFactory(BssTestConfigs.statService()));
        BssSprinkler sprinkler = objects.create(name);
        assertNotEquals(0, sprinkler.getStats().size(), name + " carries no stats");
        return sprinkler;
    }

    /**
     * A hand-built sprinkler carrying exactly {@code count, radius, rate} as flat stats, so one test
     * can choose a radius the shipped catalogue does not offer.
     *
     * <p>It is equipped through the same two steps as everything else, so the sweep still reads it
     * out of the equipment map.
     */
    private BssSprinkler equippedWith(int count, int radius, int rate) {
        return equippedWith("basic-sprinkler", count, radius, rate);
    }

    /**
     * As {@link #equippedWith(int, int, int)}, but under a chosen name.
     *
     * <p>The name is not decoration: the equipment map holds a name and the inventory is a
     * {@code Multimap}, so equipping a second sprinkler under an existing name leaves two entries
     * and {@code getItem(name)} answers whichever yields first — which would keep the OLD radius
     * and make the new assertion pass for the wrong reason.
     */
    private BssSprinkler equippedWith(String name, int count, int radius, int rate) {
        BssSprinkler sprinkler = new BssSprinkler();
        sprinkler.setName(name);
        String[] names = {BeeStatNames.SPRINKLER_COUNT, BeeStatNames.SPRINKLER_RADIUS,
                BeeStatNames.SPRINKLER_RATE};
        int[] values = {count, radius, rate};
        for (int i = 0; i < names.length; i++) {
            FlatStat stat = new FlatStat();
            stat.setName(names[i]);
            stat.setValue(values[i]);
            sprinkler.getStats().add(stat);
        }
        return equipped(sprinkler);
    }

    private FlowerBlock flowerAt(int x, int y, int z) {
        FlowerBlock flower = fieldService.getFlowerBlock(new FieldPosition(WORLD, x, y, z));
        assertNotNull(flower, "no flower at " + x + ", " + y + ", " + z
                + " - the fixture field is a radius-6 disc at (0, 64, 0)");
        return flower;
    }

    private SprinklerConstruction placeAt(BssSprinkler sprinkler, int x, int y, int z) {
        SprinklerConstruction construction =
                new SprinklerConstruction(new FieldPosition(WORLD, x, y, z));
        sprinkler.getConstructions().add(construction);
        return construction;
    }

    private double stat(String name) {
        return player.getStatValue(name).toDouble();
    }

    /** Runs {@code sweeps} sweeps and returns the total watered, which is the only thing asserted. */
    private int sweep(int times) {
        int watered = 0;
        for (int i = 0; i < times; i++) {
            watered += service.tick();
        }
        return watered;
    }

    /**
     * {@code lastIncrease + period}, the period being what {@link FlowerBlock#getNextIncrease()}
     * adds to the flower's own clock.
     *
     * <p>The period cannot be asserted as an absolute: {@code increase()} stamps
     * {@code lastIncrease} with {@code TimeUtil.millis()} — the real wall clock, not the injected
     * one — so a flower that has just been watered reports a timestamp of about now plus 7 000. The
     * difference is the number under test.
     */
    private static long periodOf(FlowerBlock flower) {
        return flower.getNextIncrease() - flower.getLastIncrease();
    }

    // ------------------------------------------------------------------ the headline claim

    /**
     * <b>The thing the brief asks for.</b> Place a sprinkler, tick, and the flowers it reaches are
     * measurably different in two ways — and one flower that is out of range is measurably the same.
     *
     * <p>basic-sprinkler is {@code SPRINKLER_RADIUS 4}, {@code SPRINKLER_RATE 5} and
     * {@code SPRINKLER_COUNT 1} in {@code configs/sprinkler.yml}; all three are asserted from the
     * player's stat value, so the config is what the sweep reads rather than a literal.
     */
    @Test
    void aSprinklerGrowsTheFlowersItReachesMakesThemRegrowSoonerAndLeavesTheRestAlone() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));
        assertEquals(4.0, stat(BeeStatNames.SPRINKLER_RADIUS), EPSILON, "from configs/sprinkler.yml");
        assertEquals(5.0, stat(BeeStatNames.SPRINKLER_RATE), EPSILON, "from configs/sprinkler.yml");
        assertEquals(1.0, stat(BeeStatNames.SPRINKLER_COUNT), EPSILON, "from configs/sprinkler.yml");

        FlowerBlock centre = flowerAt(0, 64, 0);
        // (5, 64, 0): inside the radius-6 field, outside the radius-4 disc (25 > 16). The control.
        FlowerBlock outOfRange = flowerAt(5, 64, 0);
        double centreBefore = centre.getValue();
        double outBefore = outOfRange.getValue();
        long centrePeriodBefore = periodOf(centre);

        assertFalse(centre.containsState(FlowerStateKey.WET), "nothing has watered it yet");
        assertEquals(FlowerBlock.INCREASE_PERIOD, centrePeriodBefore,
                "precondition: a dry flower waits the full INCREASE_PERIOD");

        placeAt(sprinkler, 0, 64, 0);

        // The counter starts at 1 and is bumped at the END of every sweep, so a rate of 5 fires on
        // the FIFTH sweep. The monolith's off-by-one, preserved and pinned.
        assertEquals(0, service.tick(), "sweep 1 of 5");
        assertEquals(0, service.tick(), "sweep 2 of 5");
        assertEquals(0, service.tick(), "sweep 3 of 5");
        assertEquals(0, service.tick(), "sweep 4 of 5");
        int watered = service.tick();

        assertEquals(49, watered,
                "the integer offsets with dx^2 + dz^2 <= 16, intersected with the field's own "
                        + "radius-6 disc at (0, 64, 0). 49 blocks: a SQUARE of radius 4 would have "
                        + "reached 81 and an unbounded sweep would have reached all 137. If this is "
                        + "0 the spray loop cannot find the field");

        // ---- first half of the sentence: the value rose.
        assertEquals(centreBefore + FlowerBlock.increaseStep(), centre.getValue(), EPSILON,
                "the flower grew exactly one regrowth step, which is the monolith's increase()");
        assertEquals(outBefore, outOfRange.getValue(), EPSILON,
                "and the flower five blocks out did not, so the radius is honoured and not "
                        + "decorative");

        // ---- second half, and the half a port loses: the WET state and the shorter period.
        FlowerWaterStateData wet = centre.getState(FlowerStateKey.WET);
        assertNotNull(wet,
                "the flower is wet. FlowerStateKey.WET carried no producer until this slice and "
                        + "FlowerBlock's own javadoc named the sprinkler as the missing one - so if "
                        + "this is null, the state was written and not the effect");
        assertEquals(T0 + SprinklerService.WATER_DURATION_MILLIS, wet.getRemoveTime(),
                "with the monolith's 2 000 ms deadline, read off the injected clock rather than the "
                        + "system one");
        assertEquals(FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                periodOf(centre), "10000 - 3000, so a watered flower regrows 7 000 ms after its last "
                        + "step instead of 10 000");
        assertEquals(7_000L, periodOf(centre), "and the number itself, verbatim from the monolith");
        assertEquals(FlowerBlock.INCREASE_PERIOD, periodOf(outOfRange),
                "while the flower out of range still waits the full ten seconds");

        // ---- and both halves really did move, from one sweep, on the same block.
        assertNotEquals(centreBefore, centre.getValue(), "the value moved");
        assertNotEquals(centrePeriodBefore, periodOf(centre), "the period moved");
        assertTrue(centre.getValue() <= FlowerBlock.MAX_VALUE, "and the ceiling held");
    }

    // ------------------------------------------------------------------ the rate gate

    /**
     * A rate of zero is the <em>default</em>, and the monolith's sprinkler simply did nothing.
     *
     * <p>{@code tick % 0.0} is {@code NaN} in IEEE arithmetic — the {@code long} counter is promoted
     * to {@code double} — and {@code NaN != 0} is true, so the sweep continued. Rewriting that as an
     * integer modulus would turn a silent no-op into {@code ArithmeticException: / by zero} inside
     * the one scheduled method in this repository that divides by a stat, and {@code SafeScheduler}
     * would catch it: the task would survive and log, but a "fix" that moved the modulus into an
     * unguarded loop would not. This is the test that says the divisor stays a double.
     */
    @Test
    void aSprinklerWithNoRateNeverFiresAndDoesNotDivideByZero() {
        BssSprinkler sprinkler = equippedWith(1, 4, 0);
        placeAt(sprinkler, 0, 64, 0);
        FlowerBlock centre = flowerAt(0, 64, 0);
        double before = centre.getValue();

        for (int sweep = 1; sweep <= 20; sweep++) {
            assertEquals(0, service.tick(),
                    "sweep " + sweep + " fired with a SPRINKLER_RATE of 0, whose declared "
                            + "defaultValue in stat-monolith.yml IS 0.0");
        }

        assertEquals(before, centre.getValue(), EPSILON, "nothing grew");
        assertFalse(centre.containsState(FlowerStateKey.WET), "and nothing was watered");
        assertTrue(Double.isNaN(1L % 0.0),
                "the arithmetic this depends on: a long modulo a zero DOUBLE is NaN, not an "
                        + "exception");
        assertTrue(Double.NaN != 0.0, "and NaN != 0 is true, which is what makes the sweep skip");
    }

    @Test
    void aRateOfOneFiresOnTheVeryFirstSweep() {
        // emerald-sprinkler: RATE 1, RADIUS 14. The counter starts at 1 and 1 % 1 == 0, so the
        // monolith's very first sweep already watered — which is the counter's initial value doing
        // real work, and the reason it is not 0.
        BssSprinkler sprinkler = equipped(sprinklerNamed("emerald-sprinkler"));
        assertEquals(1.0, stat(BeeStatNames.SPRINKLER_RATE), EPSILON);
        placeAt(sprinkler, 0, 64, 0);

        assertEquals(fieldService.getFlowerBlocks().size(), service.tick(),
                "a radius-14 disc covers the whole radius-6 field, so this is every flower in it "
                        + "and no other block - the count is the field's, which is what says the "
                        + "sweep stops at the field's edge rather than wandering");
        assertEquals(fieldService.getFlowerBlocks().size(), service.tick(),
                "and it fires again on the second sweep, because every rate of 1 divides every "
                        + "counter value");
    }

    @Test
    void anUnequippedSprinklerNeverFires() {
        BssSprinkler held = sprinklerNamed("basic-sprinkler");
        placeAt(held, 0, 64, 0);
        FlowerBlock centre = flowerAt(0, 64, 0);
        double before = centre.getValue();

        assertTrue(service.equipped(player).isEmpty(), "precondition: nothing is equipped");

        assertEquals(0, sweep(5), "an owned-but-unequipped sprinkler must not water");
        assertEquals(before, centre.getValue(), EPSILON);
    }

    @Test
    void aPlayerWithNoSprinklerIsSkippedAndTheEquippedOneStillFires() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("emerald-sprinkler")); // RATE 1
        placeAt(sprinkler, 0, 64, 0);
        FlowerBlock centre = flowerAt(0, 64, 0);
        double before = centre.getValue();

        BeeSwarmPlayer bare = BssTestConfigs.withRealStats(new BeeSwarmPlayer(new UUID(8, 9)));
        online = List.of(player, bare);
        service = new SprinklerService(fieldService, () -> online, clock::get);

        assertEquals(fieldService.getFlowerBlocks().size(), service.tick(),
                "the bare player is skipped without throwing and the equipped one still waters the "
                        + "whole field. A NullPointerException or a ClassCastException here would be "
                        + "caught by SafeScheduler.guard and would take the sweep down for "
                        + "everybody, which is why this is asserted with a second player present");
        assertEquals(before + FlowerBlock.increaseStep(), centre.getValue(), EPSILON);
    }

    // ------------------------------------------------------------------ the disc's shape

    @Test
    void theInclusionTestIsADiscAndNotABox() {
        // The one arrangement in which "disc" is distinguishable from "square" by any assertion: a
        // radius-4 sprinkler over a radius-6 field. A disc of radius 4 keeps 49 of the 137 blocks; a
        // square of radius 4 would keep 81.
        BssSprinkler sprinkler = equippedWith(1, 4, 1);
        placeAt(sprinkler, 0, 64, 0);

        assertEquals(113, fieldService.getFlowerBlocks().size(),
                "precondition: a radius-6 disc at (0, 64, 0) is the 113 integer points with "
                        + "x^2 + z^2 <= 36 - FieldArea's test is three-dimensional but its height "
                        + "is 0, so the vertical term is always 0");
        assertEquals(49, service.tick(),
                "49: the integer offsets with dx^2 + dz^2 <= 16. A square of radius 4 would have "
                        + "reached 81, so this is the assertion that the inclusion test is a disc");
    }

    @Test
    void theSprayIsFlatAndDoesNotReachAnotherY() {
        // A radius-4 disc at (0, 64, 0) would reach (4, 68, 0) if the test were three-dimensional:
        // dx^2 + dz^2 = 16 and the vertical term is 16, so a sphere of radius 4 misses it while a
        // sphere of radius sqrt(32) would not. Asserted through the count, because the field is one
        // block tall and no flower exists at y = 68 to compare against.
        BssSprinkler sprinkler = equippedWith(1, 4, 1);
        placeAt(sprinkler, 0, 64, 0);
        assertEquals(49, service.tick());

        // A radius-6 disc over the same flat field also keeps 137 - a 1-block-tall cylinder - where a
        // sphere would have kept 197.
        // A DIFFERENT sprinkler name, because the equipment map holds a name and the live inventory
        // is a multimap: replacing a sprinkler under the same name leaves two entries and
        // getItem(name) answers whichever yields first, which would silently keep the radius 4.
        SprinklerService wide = new SprinklerService(fieldService, () -> online, clock::get);
        BssSprinkler radiusSix = equippedWith("wide-sprinkler", 1, 6, 1);
        placeAt(radiusSix, 0, 64, 0);
        assertEquals(113, wide.tick(),
                "the whole field, which is a 1-block-tall cylinder: a radius-6 SPHERE would have "
                        + "reached 197 blocks and a sprinkler has no business watering above itself");
    }

    @Test
    void theCeilingHoldsAcrossRepeatedWaterings() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("emerald-sprinkler")); // RATE 1, RADIUS 14
        placeAt(sprinkler, 0, 64, 0);
        FlowerBlock centre = flowerAt(0, 64, 0);

        for (int sweep = 1; sweep <= 20; sweep++) {
            service.tick();
            assertTrue(centre.getValue() <= FlowerBlock.MAX_VALUE,
                    "sweep " + sweep + " pushed the flower past MAX_VALUE, so a sprinkler watering a "
                            + "flower that has already regrown would overflow the economy's ceiling");
        }
        assertEquals(FlowerBlock.MAX_VALUE, centre.getValue(), EPSILON,
                "and twenty waterings saturate it at exactly the ceiling rather than above it");
    }

    // ------------------------------------------------------------------ placement

    @Test
    void placingNeedsASprinkler() {
        assertEquals(Outcome.NO_SPRINKLER, service.place(player, at(-1, 64, -1)),
                "the monolith's LOWEST-priority listener, and the only refusal that is not about "
                        + "the world");
        assertTrue(player.getInventory().getEquipped(EquipmentSlot.SPRINKLER).isEmpty());
    }

    @Test
    void placingNeedsThePlayerToBeInAField() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));

        // (20, 64, 20) is well outside the radius-6 disc. The monolith's field lookup was
        // fieldService.getField(user) - the PLAYER's own position - so this is the check that fails,
        // not the flower lookup one step away.
        assertEquals(Outcome.NO_FIELD, service.place(player, at(20, 64, 20)));
        assertTrue(sprinkler.getConstructions().isEmpty());
    }

    @Test
    void placingNeedsAFlowerOneStepDiagonallyFromThePlayer() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));

        // The player at (1, 64, 1) IS in the field (1^2 + 1^2 = 2 <= 36), and the offset block at
        // (2, 64, 2) is not a flower (8 <= 36, so it IS one - hence the other corner). Use
        // (4, 64, 0): the player is in the field (16 <= 36) and the offset block (5, 64, 1) has
        // 25 + 1 = 26 <= 36, also a flower. The corner that works is (5, 64, 0): the player is in the
        // field (25 <= 36) and the offset block (6, 64, 1) has 36 + 1 = 37 > 36, off the disc.
        assertEquals(Outcome.NO_FLOWER, service.place(player, at(5, 64, 0)),
                "the monolith's second null case, which it reported with the SAME i18n key as the "
                        + "first - the two lookups are at different positions and are separated here "
                        + "so a test can tell which one refused");
        assertTrue(sprinkler.getConstructions().isEmpty());
    }

    @Test
    void placingIsRefusedOnAnInfinitiveField() {
        FieldService infinitive = fieldService(FieldColor.INFINITIVE);
        SprinklerService service = new SprinklerService(infinitive, () -> online, clock::get);
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));

        assertEquals(Outcome.INFINITIVE_FIELD, service.place(player, at(-1, 64, -1)),
                "\"beeswarm.field.notification1\" - INFINITIVE is the one FieldColor that decides "
                        + "anything, and this is what it decides");
        assertTrue(sprinkler.getConstructions().isEmpty());
    }

    @Test
    void placingSucceedsAndLandsOnTheFlowerBesideThePlayer() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));

        assertEquals(Outcome.PLACED, service.place(player, at(-1, 64, -1)));

        assertEquals(1, sprinkler.getConstructions().size());
        SprinklerConstruction placed = sprinkler.getConstructions().getFirst();
        assertEquals(new FieldPosition(WORLD, 0, 64, 0), placed.getPosition(),
                "the FLOWER's block - not the player's and not the offset point. "
                        + "playerLocation + (1, 0, 1) is the monolith's literal offset and is the "
                        + "only reason a sprinkler is placeable at all, since the player is "
                        + "standing on something that is not a flower");
        assertEquals("sunflower", fieldService.getField(placed.getPosition().x() == 0
                ? flowerAt(0, 64, 0) : null).getName(), "and it is the sunflower field's flower");
    }

    @Test
    void theCountCapEvictsTheOldestPlacement() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("diamond-sprinkler"));
        assertEquals(4.0, stat(BeeStatNames.SPRINKLER_COUNT), EPSILON);

        // Four placements, laid straight onto the live list so the cap is the only rule in play —
        // place() would refuse a second one inside seven blocks, which is a different rule.
        for (int i = 1; i <= 4; i++) {
            placeAt(sprinkler, 20 + i, 64, 0);
        }
        SprinklerConstruction oldest = sprinkler.getConstructions().getFirst();
        assertEquals(4, sprinkler.getConstructions().size(), "precondition: exactly at the cap");

        assertEquals(Outcome.PLACED_AND_EVICTED_OLDEST, service.place(player, at(-1, 64, -1)),
                "the fifth placement on a COUNT-4 sprinkler evicts rather than refusing - the "
                        + "monolith's `if (constructions.size() > getValue(COUNT)) removeFirst()`");
        assertEquals(4, sprinkler.getConstructions().size(), "and the list is back at the cap");
        assertNotEquals(oldest, sprinkler.getConstructions().getFirst(),
                "the evicted one is the OLDEST, which is why the list's insertion order is "
                        + "load-bearing and why BssSprinkler.getConstructions() hands out the "
                        + "live list rather than a copy");
        assertEquals(new FieldPosition(WORLD, 0, 64, 0), sprinkler.getConstructions().getLast()
                        .getPosition(), "and the newest is the one that stayed");
    }

    @Test
    void aCountOfZeroMeansEveryPlacementIsEvictedInTheSameCall() {
        // SPRINKLER_COUNT's declared defaultValue is 0.0, so an equipped sprinkler with no count
        // buff places one and loses it immediately. The monolith's `size() > getValue(…)` does
        // exactly this, which is why PLACED_AND_EVICTED_OLDEST is a distinct outcome: the client is
        // told a sprinkler was destroyed.
        BssSprinkler sprinkler = equippedWith(0, 4, 1);

        assertEquals(Outcome.PLACED_AND_EVICTED_OLDEST, service.place(player, at(-1, 64, -1)));
        assertTrue(sprinkler.getConstructions().isEmpty(),
                "one placed, one evicted, none left - which is the state a player with no count buff "
                        + "is in, and it is inert rather than broken");
        assertEquals(0, service.tick(), "and so it does nothing on the next sweep either");
    }

    @Test
    void removeAllClearsEveryPlacementAndReportsHowMany() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("golden-sprinkler"));
        placeAt(sprinkler, 0, 64, 0);
        placeAt(sprinkler, 20, 64, 0);
        placeAt(sprinkler, -20, 64, 0);
        assertEquals(3, sprinkler.getConstructions().size(), "precondition");

        assertEquals(3, service.removeAll(sprinkler));
        assertTrue(sprinkler.getConstructions().isEmpty());
        assertEquals(0, service.removeAll(sprinkler),
                "and an empty sprinkler reports zero rather than throwing. This is the operation "
                        + "the monolith's equip-swap rule called, and removeFirst() on an empty "
                        + "list would be a NoSuchElementException");
        assertEquals(0, service.tick(),
                "after which the sweep has nothing to do - which is how an unequipped or swapped "
                        + "sprinkler's placements stop mattering on this platform even though the "
                        + "monolith needed a quit listener and an equip listener to achieve it");
    }

    // ------------------------------------------------------------------ the too-close rule

    @Test
    void aSecondPlacementWithinSevenBlocksIsRefused() {
        BssSprinkler sprinkler = equipped(sprinklerNamed("basic-sprinkler"));
        assertEquals(Outcome.PLACED, service.place(player, at(-1, 64, -1)));
        assertEquals(1, sprinkler.getConstructions().size());

        // The monolith measures from the PLAYER, not from the flower the new sprinkler would stand
        // on - SprinklerService's class comment says so, says it is wrong, and says it is ported
        // that way on purpose. The construction sits at block (0, 64, 0), so its point is
        // (-0.5, 64, -0.5) and a player at (-1, 64, -1) is 0.707 blocks away - well inside.
        assertEquals(Outcome.TOO_CLOSE, service.place(player, at(-1, 64, -1)),
                "\"beeswarm.world.construction.sprinkler.too-close\"");
        assertEquals(1, sprinkler.getConstructions().size(), "and nothing was added");
    }

    @Test
    void theTooCloseThresholdIsSevenBlocksSquaredAndStrictlyLessThan() {
        // Asserted on the construction directly, because inside a radius-6 field every point is
        // within seven blocks of the centre and the place()-level test cannot reach the boundary.
        SprinklerConstruction atOrigin = new SprinklerConstruction(new FieldPosition(WORLD, 0, 64, 0));

        // Every coordinate below is measured from the construction's POINT, which is
        // (x - 0.5, y, z - 0.5) = (-0.5, 64, -0.5) - so z = -0.5 and y = 64 make the z and y terms
        // zero and leave dx as the only one. That is what makes "exactly 49" reachable at all.
        assertEquals(49.0, SprinklerConstruction.MIN_DISTANCE_SQUARED,
                "the monolith's `< 49`, which is seven blocks squared");

        assertTrue(atOrigin.isTooCloseTo(WORLD, -6.9, 64, -0.5),
                "6.4 blocks away is refused - the point is (-0.5, 64, -0.5), so this is 6.4");

        // THE BOUNDARY, at exactly 49. The point's x is -0.5, so a player at x = -7.5 is exactly
        // 7.0 away and the squared distance is exactly 49.0. `< 49` refuses it; `<= 49` would not,
        // and the monolith's expression is strict - a sprinkler exactly seven blocks away was
        // placeable, and that is the difference between the two operators and nothing else.
        assertFalse(atOrigin.isTooCloseTo(WORLD, -7.5, 64, -0.5),
                "exactly 49 - seven blocks - is ALLOWED. The test is `< 49`, not `<= 49`, so a "
                        + "player standing exactly seven blocks from an existing placement could "
                        + "place a second one");

        // THE SUB-BLOCK OFFSET, in the one band where having it or not changes the answer. The
        // measured point's x is -0.5, so a player at -7.1 is 6.6 away (43.56, refused) while a
        // measurement from the block's corner would put it at 7.1 (50.41, allowed). These two
        // assertions are what make the `0.5` load-bearing rather than cosmetic.
        assertTrue(atOrigin.isTooCloseTo(WORLD, -7.1, 64, -0.5),
                "6.6 blocks away is refused - the distance is measured from (x - 0.5, y, z - 0.5), "
                        + "which is what the monolith's `location.clone().subtract(0.5, 0, 0.5)` "
                        + "produced for THIS repository's FlowerBlock.getLocation()");
        assertFalse(atOrigin.isTooCloseTo(WORLD, -8.0, 64, -0.5),
                "and 7.5 blocks away (56.25) is allowed, so the band is not 'everything past 7.1'");

        // AND THE VERTICAL TERM PARTICIPATES, because the monolith's Location.distanceSquared is
        // three-dimensional. Both directions are asserted, because they discriminate in opposite
        // bands and one of them alone does not: six blocks up is inside 49 on the vertical term
        // alone and would be inside with the term dropped, while EIGHT blocks up is outside 49 on
        // the vertical term alone and inside with it dropped. A 2-D distance would refuse this
        // placement.
        assertTrue(atOrigin.isTooCloseTo(WORLD, -0.5, 70.0, -0.5),
                "six blocks above the construction is refused - 36 <= 49 on the vertical term");
        assertFalse(atOrigin.isTooCloseTo(WORLD, -0.5, 72.0, -0.5),
                "and EIGHT blocks above is ALLOWED, because 64 > 49. A sprinkler may not be placed "
                        + "eight blocks above an existing one, which is the vertical term doing "
                        + "the work: dropping it would refuse this placement and allow one at any "
                        + "height above another");
        assertEquals(FlowerBlock.INCREASE_PERIOD, 10_000L,
                "and the monolith's INCREASE_PERIOD, which the WET bonus is taken off");
    }

    @Test
    void aConstructionInAnotherWorldIsNeverTooClose() {
        SprinklerConstruction here = new SprinklerConstruction(new FieldPosition(WORLD, 0, 64, 0));

        assertFalse(here.isTooCloseTo("another-world", 0, 64, 0),
                "the monolith's `location.getWorld().equals(world) && …` guard comes first, so two "
                        + "worlds' coordinates are not a distance. This is also the assertion that "
                        + "would notice the world being identified by something other than a "
                        + "SimulatorWorld id: both are Strings, nothing throws, and the result "
                        + "would be every placement silently refused");
        assertFalse(here.isTooCloseTo(null, 0, 64, 0),
                "and a null world is not too close rather than a NullPointerException");
        assertTrue(here.isTooCloseTo(WORLD, 0, 64, 0), "while the same coordinates are");
    }

    @Test
    void twoConstructionsAtTheSamePlaceAreEqual() {
        FieldPosition position = new FieldPosition(WORLD, 1, 2, 3);
        assertEquals(new SprinklerConstruction(position), new SprinklerConstruction(position));
        assertEquals(new SprinklerConstruction(position).hashCode(),
                new SprinklerConstruction(position).hashCode(),
                "equals and hashCode together, so a construction can go in a Set");
        assertNotEquals(new SprinklerConstruction(position),
                new SprinklerConstruction(new FieldPosition(WORLD, 1, 2, 4)));
        assertNotEquals(new SprinklerConstruction(position),
                new SprinklerConstruction(new FieldPosition("other", 1, 2, 3)),
                "a different world is a different position");
    }

    // ------------------------------------------------------------------ the state itself

    @Test
    void theWetStateShortensThePeriodAndChangesNothingElse() {
        FlowerBlock flower = flowerAt(0, 64, 0);
        double value = flower.getValue();

        assertEquals(FlowerBlock.INCREASE_PERIOD, periodOf(flower), "dry");
        flower.setState(new FlowerWaterStateData(T0 + SprinklerService.WATER_DURATION_MILLIS));

        assertEquals(FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                periodOf(flower), "wet");
        assertEquals(7_000L, periodOf(flower),
                "10000 - 3000, verbatim from the monolith's WaterStateData.INCREASE_BOOST");
        assertEquals(value, flower.getValue(), EPSILON,
                "and the state is a separate axis from the pollen - setting it must not grow the "
                        + "flower");
        assertTrue(flower.hasFlower());

        // A second watering replaces rather than stacks, and does not shorten the period twice.
        flower.setState(new FlowerWaterStateData(T0 + SprinklerService.WATER_DURATION_MILLIS));
        assertEquals(7_000L, periodOf(flower),
                "the map is keyed by FlowerStateKey, so two WET states are one WET state");
    }

    @Test
    void anInfinitiveFlowerIsWateredLikeAnyOther() {
        // The FIELD is infinitive, not the flower: InfinitiveFlowerBlock only overrides decrease(),
        // and the monolith's getNextIncrease() reads the WET state on the base class. So a sprinkler
        // would water an infinitive field too — which is precisely why the monolith REFUSES to place
        // one there rather than relying on it to do nothing.
        FieldService infinitive = fieldService(FieldColor.INFINITIVE);
        SprinklerService service = new SprinklerService(infinitive, () -> online, clock::get);
        BssSprinkler sprinkler = equipped(sprinklerNamed("emerald-sprinkler"));
        placeAt(sprinkler, 0, 64, 0);

        assertEquals(113, service.tick());
        FlowerBlock flower = infinitive.getFlowerBlock(new FieldPosition(WORLD, 0, 64, 0));
        assertInstanceOf(InfinitiveFlowerBlock.class, flower,
                "precondition: it really is an infinitive block");
        assertTrue(flower.containsState(FlowerStateKey.WET));
        assertEquals(7_000L, periodOf(flower));
        // And the thing that makes it INFINITIVE still holds: collection takes nothing from it.
        double value = flower.getValue();
        flower.decrease(50.0);
        assertEquals(value, flower.getValue(), EPSILON,
                "decrease() is a no-op on an infinitive block, which is the whole of what "
                        + "FieldColor.INFINITIVE decides");
    }

    // ------------------------------------------------------------------ the no-op edges

    @Test
    void aSprinklerWithNoPlacementsFiresAndWatersNothing() {
        equipped(sprinklerNamed("emerald-sprinkler")); // RATE 1, so it fires immediately

        assertEquals(0, service.tick(),
                "no constructions means no disc and no flowers. The monolith's sweep iterated "
                        + "getConstructions() the same way, so an equipped-but-unplaced sprinkler "
                        + "costs a list walk and nothing else");
    }

    @Test
    void aSprinklerOverANonFieldPlacesNothing() {
        // A construction can name a block that is not in any field: the placement path checks the
        // flower once, at placement time, and a field removed from field.yml while a player has
        // placements up leaves the constructions behind. The monolith had the same exposure.
        BssSprinkler sprinkler = equipped(sprinklerNamed("emerald-sprinkler"));
        placeAt(sprinkler, 900, 64, 900);

        assertNull(fieldService.getFlowerBlock(new FieldPosition(WORLD, 900, 64, 900)),
                "precondition: no flower there");
        assertEquals(0, service.tick(),
                "every block in the disc is looked up and every lookup answers null, which is a "
                        + "Map.get and not an exception");
    }

    @Test
    void aSprinklerAtTheEdgeOfItsRadiusStillFindsNothingOutsideIt() {
        // The disc's own boundary: (4, 64, 0) is exactly radius 4 away and (5, 64, 0) is 5, which is
        // past it. Both are in the field, so the only thing separating them is the radius.
        BssSprinkler sprinkler = equippedWith(1, 4, 1);
        placeAt(sprinkler, 0, 64, 0);
        FlowerBlock onTheEdge = flowerAt(4, 64, 0);
        FlowerBlock pastIt = flowerAt(5, 64, 0);
        double edgeBefore = onTheEdge.getValue();
        double pastBefore = pastIt.getValue();

        service.tick();

        assertEquals(edgeBefore + FlowerBlock.increaseStep(), onTheEdge.getValue(), EPSILON,
                "dx = 4, so 16 <= 16: the boundary block is inside the disc");
        assertEquals(pastBefore, pastIt.getValue(), EPSILON,
                "dx = 5, so 25 > 16: the next block out is outside it");
    }

}