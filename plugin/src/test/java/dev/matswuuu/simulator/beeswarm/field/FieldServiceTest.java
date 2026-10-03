package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.TimeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Field expansion, lookup and the regrowth sweep.
 *
 * <p>No {@code dev.matswuuu.config} and no live server: the fields are assembled in code and the one
 * Bukkit type that appears, {@link Location}, is constructed over a mocked {@link World}. The shipped
 * {@code configs/field.yml} is a separate concern and {@code FieldConfigTest} covers it.
 *
 * <h2>Which world a flower is keyed by</h2>
 *
 * <p>A {@link FieldPosition}'s world is a {@link dev.matswuuu.simulator.world.SimulatorWorld} id,
 * and a Bukkit {@link World} is turned into one by the {@link WorldIds} table this class supplies —
 * {@link TestWorldIds#NAMED} for the tests that do not care, and an explicit
 * {@link TestWorldIds#builder()} table for {@link #aBukkitWorldNameIsTranslatedRatherThanUsed}.
 *
 * <p>That second one exists because {@link #WORLD} is used for <em>both</em> sides in most of this
 * file — the {@link FieldArea} and the mocked {@link World#getName()} — which made the two
 * conventions equal by construction and so let every assertion below pass without saying anything
 * about which one the lookup reads. A real server never has them equal: {@code field.yml} declares
 * the platform id {@code apiary} and Bukkit names the loaded directory something else. So the
 * convention is pinned once, deliberately, with two different strings.
 */
class FieldServiceTest {

    private static final String WORLD = "test-world";

    /**
     * The platform world id the fields are configured in — the value a
     * {@link dev.matswuuu.simulator.world.SimulatorWorld} would carry.
     *
     * <p>On purpose <b>not</b> equal to {@link #WORLD}, so {@link #aBukkitWorldNameIsTranslatedRatherThanUsed}
     * can prove the lookup does not simply compare two strings that happen to coincide.
     */
    private static final String PLATFORM_WORLD = "apiary";

    private long pinnedClock;

    @BeforeEach
    void pinTheClock() {
        pinnedClock = TimeUtil.currentTimeMillis;
    }

    @AfterEach
    void releaseTheClock() {
        TimeUtil.currentTimeMillis = pinnedClock;
    }

    /** A disc of radius 2 at {@code (0, 64, 0)}: the 13 blocks with x^2 + z^2 <= 4. */
    private static Field field(String name, int beesRequired, FieldColor fieldColor) {
        return field(name, beesRequired, fieldColor, 0, new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));
    }

    private static Field field(String name,
                               int beesRequired,
                               FieldColor fieldColor,
                               int value,
                               FieldArea area) {
        return new Field(name, beesRequired, value, fieldColor,
                Map.of(PollenColor.WHITE, 60.0, PollenColor.RED, 40.0), area);
    }

    private static Location location(double x, double y, double z) {
        return locationIn(WORLD, x, y, z);
    }

    private static Location elsewhere(double x, double y, double z) {
        return locationIn("some-other-world", x, y, z);
    }

    private static Location locationIn(String worldName, double x, double y, double z) {
        return new Location(world(worldName), x, y, z);
    }

    /**
     * A mocked Bukkit {@link World} that answers {@link World#getName()} with {@code bukkitName}.
     *
     * <p><b>A Bukkit world NAME, which is not what a {@link FieldPosition} stores.</b> The two are
     * kept distinct on purpose now — see {@link #aBukkitWorldNameIsTranslatedRatherThanUsed}, which
     * is the test that fails if anything here starts reading {@code getName()} again.
     */
    private static World world(String bukkitName) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(bukkitName);
        return world;
    }

    // ---------------------------------------------------------------- expansion

    @Test
    void everyBlockOfTheAreaBecomesAFlower() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertEquals(13, service.getField("sunflower").getFlowers().size(),
                "a radius-2 disc at height 0 is 13 blocks, not a 5x5 square");
        assertEquals(13, service.getFlowerBlocks().size());
    }

    @Test
    void theAreaIsCentredOnTheBlocksMid() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNotNull(service.getFlowerBlock(location(0, 64, 0)), "the centre block");
        assertNotNull(service.getFlowerBlock(location(-2, 64, 0)), "a block exactly on the radius");
        assertNotNull(service.getFlowerBlock(location(1, 64, 1)), "x^2 + z^2 == 2, inside");
        assertNull(service.getFlowerBlock(location(2, 64, 1)), "x^2 + z^2 == 5, outside");
        assertNull(service.getFlowerBlock(location(0, 65, 0)), "one layer up: the area has height 0");
    }

    @Test
    void aLocationFloorsToItsBlock() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        // The monolith's Location.toBlockKey() floored too, so a click at the top of a flower block
        // found that block and a click at -0.2 found the block at -1.
        assertNotNull(service.getFlowerBlock(location(0.5, 64.9, 0.5)));
        assertNotNull(service.getFlowerBlock(location(-0.2, 64.0, -0.2)));
    }

    @Test
    void aBlockInNoFieldIsNull() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNull(service.getFlowerBlock(location(500, 64, 500)));
        assertNull(service.getFlowerBlock((Location) null));
        assertNull(service.getFlowerBlock((org.bukkit.block.Block) null));
    }

    @Test
    void theSameCoordinatesInAnotherWorldAreNotTheSameFlower() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNotNull(service.getFlowerBlock(location(0, 64, 0)));
        assertNull(service.getFlowerBlock(elsewhere(0, 64, 0)),
                "the world is part of the key, exactly as the monolith's LocationKey(worldHash, ...) was");
    }

    /**
     * THE test for the world convention, and the one that could not be written before.
     *
     * <p>Every other test in this file builds its {@link FieldArea} from the same literal its mocked
     * {@link World#getName()} returns, so the two conventions were equal by construction and the
     * assertions proved nothing about which one the lookup used. That is not the situation on a real
     * server: {@code configs/field.yml} declares {@code world: 'apiary'}, which is the platform's
     * world id, while Bukkit calls the loaded world directory whatever it likes.
     *
     * <p>So here the two are <b>deliberately different strings</b> — the field is in the platform
     * world {@code apiary} and the location's Bukkit world is named {@code world_apiary} — and the
     * lookup still has to find the flower, because it goes through {@link WorldIds} and gets
     * {@code apiary}. Reading {@code location.getWorld().getName()} instead would key the lookup on
     * {@code world_apiary} and answer {@code null}, which is precisely the production defect this
     * convention change fixes.
     */
    @Test
    void aBukkitWorldNameIsTranslatedRatherThanUsed() {
        World bukkitWorld = world("world_apiary");
        Field sunflower = field("sunflower", 0, FieldColor.WHITE, 0,
                new FieldArea(PLATFORM_WORLD, new V3(0, 64, 0), 2, 0));
        FieldService service = new FieldService(
                TestWorldIds.builder().id(bukkitWorld, PLATFORM_WORLD).build(),
                List.of(sunflower));

        // The premise, so a reader can see the two strings really are unequal.
        assertEquals("world_apiary", bukkitWorld.getName(),
                "the Bukkit name this test is built on");
        assertEquals(PLATFORM_WORLD, sunflower.getArea().world(),
                "and the platform id the field is configured in");

        assertNotNull(service.getFlowerBlock(new Location(bukkitWorld, 0, 64, 0)),
                "a flower at the centre block of the field. The lookup keys on the platform id "
                        + PLATFORM_WORLD + ", so reading the Bukkit name would answer null here");

        assertNull(service.getFlowerBlock(new Location(world("some-unmanaged-world"), 0, 64, 0)),
                "and a Bukkit world the table does not know resolves to no id, so it is 'no flower "
                        + "here' rather than a match on a name that happens to look right");
    }

    @Test
    void aLocationWithNoWorldIsNoFlower() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));

        // A Location constructed with a null world is the "never resolved" case WorldIds answers
        // null for, and it must not reach the map with a null key.
        assertNull(service.getFlowerBlock(new Location(null, 0, 64, 0)),
                "a location with no world is 'no flower', not a NullPointerException");
    }

    @Test
    void anInfinitiveFieldIsMadeOfInfinitiveFlowers() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("ant", 20, FieldColor.INFINITIVE)));

        FlowerBlock flower = service.getFlowerBlock(location(0, 64, 0));
        assertInstanceOf(InfinitiveFlowerBlock.class, flower);
        assertTrue(flower.hasFlower());

        double before = flower.getValue();
        flower.decrease(1000.0);
        assertEquals(before, flower.getValue(), 1e-9,
                "an infinitive flower gives its pollen up without losing any");
    }

    @Test
    void flowersGetAStartingValueFromTheFieldStage() {
        // A field capped at stage 0 can only ever draw stage 0, so its starting value is exact.
        FieldService low = new FieldService(TestWorldIds.NAMED, List.of(field("a", 0, FieldColor.WHITE, 0,
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0))));

        for (FlowerBlock flower : low.getFlowerBlocks()) {
            assertEquals(FlowerBlock.valueForStage(0), flower.getValue(), 1e-9,
                    "stage 0 is a third full, not an empty block");
            assertTrue(flower.hasFlower());
        }
    }

    @Test
    void aFieldCanStartAtAnyOfItsStages() {
        // The monolith's weights are i -> i + 1.45, so a field capped at stage 2 draws 2 half the
        // time and 0 about a twentieth. A single flower is therefore one of the three values, and
        // never more than the ceiling.
        FieldService mixed = new FieldService(TestWorldIds.NAMED, List.of(field("b", 0, FieldColor.WHITE,
                FlowerBlock.STAGES - 1, new FieldArea(WORLD, new V3(0, 64, 0), 2, 0))));

        List<Double> allowed = List.of(
                FlowerBlock.valueForStage(0), FlowerBlock.valueForStage(1),
                FlowerBlock.valueForStage(2));
        for (FlowerBlock flower : mixed.getFlowerBlocks()) {
            assertTrue(allowed.contains(flower.getValue()),
                    "starting value " + flower.getValue() + " is not one of " + allowed);
            assertTrue(flower.getValue() <= FlowerBlock.MAX_VALUE,
                    "starting value " + flower.getValue() + " exceeds the ceiling");
        }
    }

    @Test
    void theTopStageIsAFullFlower() {
        assertEquals(FlowerBlock.MAX_VALUE, FlowerBlock.valueForStage(FlowerBlock.STAGES - 1), 1e-9);
        assertTrue(FlowerBlock.valueForStage(0) < FlowerBlock.valueForStage(1),
                "stages must stay ordered, as the block-data ids they replaced were");
    }

    @Test
    void aZeroWeightColourIsNeverPicked() {
        // field.yml's `mountain` is "WHITE: 0, RED: 49, BLUE: 51": a zero weight is a colour the
        // field has, that never appears in it.
        Field onlyRed = new Field("red", 0, 0, FieldColor.WHITE,
                Map.of(PollenColor.WHITE, 0.0, PollenColor.RED, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(onlyRed));

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertEquals(PollenColor.RED, flower.getColor(),
                    "a colour with weight 0 must never be drawn");
        }
    }

    // ---------------------------------------------------------------- lookup

    @Test
    void aFlowerResolvesToItsField() {
        Field sunflower = field("sunflower", 0, FieldColor.WHITE);
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(sunflower));

        assertSame(sunflower, service.getField(service.getFlowerBlock(location(0, 64, 0))));
        assertNull(service.getField((FlowerBlock) null), "the monolith's null guard, kept");
        assertNull(service.getField((Location) null));
        assertNull(service.getField("no-such-field"));
    }

    @Test
    void theBeeGateIsInclusive() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(
                field("free", 0, FieldColor.WHITE),
                field("gated", 5, FieldColor.RED)));

        assertEquals(List.of("free"), service.getOpenFields(0).stream().map(Field::getName).toList());
        assertEquals(List.of("free", "gated"),
                service.getOpenFields(5).stream().map(Field::getName).toList(),
                "exactly the required bee count opens the field");
        assertEquals(2, service.getOpenFields(1000).size());
    }

    // ---------------------------------------------------------------- regrowth

    @Test
    void regrowthStopsAtTheCeilingAcrossAWholeField() {
        // The economy property: a field full of full flowers regrows and does not go over.
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("full", 0, FieldColor.WHITE,
                FlowerBlock.STAGES - 1, new FieldArea(WORLD, new V3(0, 64, 0), 2, 0))));

        for (int sweep = 0; sweep < 20; sweep++) {
            service.regrow(Long.MAX_VALUE);
        }

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertEquals(FlowerBlock.MAX_VALUE, flower.getValue(), 1e-9,
                    "a flower that regrows without a ceiling is an unbounded economy");
        }
    }

    @Test
    void regrowthHonoursThePeriod() {
        TimeUtil.currentTimeMillis = 1_000_000L;
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));
        FlowerBlock flower = service.getFlowerBlock(location(0, 64, 0));
        double atPlacement = flower.getValue();

        // The monolith's lastIncrease also started at 0, so a flower that has never regrown reports
        // a time in the past and grows on the first sweep. Keep that; changing it is a change to
        // how fast an untouched field fills up.
        assertTrue(1_000_000L > flower.getNextIncrease(), "never regrown, so the deadline has passed");
        assertEquals(13, service.regrow(1_000_000L), "every block in the field grew");
        assertTrue(flower.getValue() > atPlacement);
        assertEquals(1_000_000L, flower.getLastIncrease());

        assertEquals(0, service.regrow(1_000_000L + FlowerBlock.INCREASE_PERIOD - 1),
                "one millisecond short of the period, nothing grows");
        assertEquals(13, service.regrow(1_000_000L + FlowerBlock.INCREASE_PERIOD));
    }

    @Test
    void aSweptFieldNeverGrowsPastTheCeiling() {
        TimeUtil.currentTimeMillis = 5_000L;
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("a", 0, FieldColor.WHITE, 0,
                new FieldArea(WORLD, new V3(0, 64, 0), 1, 0))));

        service.regrow(Long.MAX_VALUE);

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertTrue(flower.getValue() <= FlowerBlock.MAX_VALUE, "value " + flower.getValue());
        }
    }

    @Test
    void aFieldWhoseColoursAreAllZeroIsRejectedByName() {
        Field broken = new Field("ghost", 0, 0, FieldColor.WHITE,
                Map.of(PollenColor.WHITE, 0.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(TestWorldIds.NAMED, List.of(broken)));
        assertTrue(thrown.getMessage().contains("'ghost'"), thrown.getMessage());
    }

    // ---------------------------------------------------------------- the colour restriction

    /**
     * Only the monolith's three colours may key a field's weight map.
     *
     * <p>The monolith typed the map {@code Map<Field.FlowerColor, Double>} over a three-value enum.
     * This platform's key type is the wider {@link PollenColor}, which also has {@code BOMB},
     * {@code BEE}, {@code TOOL}, {@code FLAME} and {@code BUBBLE} — pollen <em>stat</em> families,
     * not flower colours. So a weight on one of those used to bind, validate, be drawn, and produce a
     * flower whose colour no block, texture or stat-driven readout in this game knows.
     */
    @Test
    void onlyTheMonolithsThreeColoursMayKeyAField() {
        assertEquals(Set.of(PollenColor.WHITE, PollenColor.RED, PollenColor.BLUE),
                FieldService.FLOWER_COLOURS,
                "the monolith's Field.FlowerColor, minus the ANY wildcard no field.yml entry uses. "
                        + "INFINITIVE is a FIELD colour, not a pollen colour - it selects "
                        + "InfinitiveFlowerBlock - so it is not one of these");
    }

    @Test
    void aColourTheMonolithNeverGrewIsRejectedByName() {
        for (PollenColor impossible : List.of(PollenColor.BOMB, PollenColor.BEE, PollenColor.TOOL,
                PollenColor.FLAME, PollenColor.BUBBLE)) {
            Field broken = new Field("unrenderable", 0, 0, FieldColor.WHITE,
                    Map.of(PollenColor.WHITE, 50.0, impossible, 50.0),
                    new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> new FieldService(TestWorldIds.NAMED, List.of(broken)),
                    impossible + " is a pollen stat family, not a flower colour, and a flower of it "
                            + "cannot be rendered");
            assertTrue(thrown.getMessage().contains("'unrenderable'"),
                    "the message names the field: " + thrown.getMessage());
            assertTrue(thrown.getMessage().contains(impossible.name()),
                    "and the colour: " + thrown.getMessage());
        }
    }

    @Test
    void theColourCheckRunsBeforeTheAllZeroOne() {
        // Order matters: a field keyed only on BOMB is all-drawable and all-impossible at once, and
        // "this field gave every colour a weight of zero" would be the wrong thing to say about it.
        Field broken = new Field("bombfield", 0, 0, FieldColor.WHITE,
                Map.of(PollenColor.BOMB, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(TestWorldIds.NAMED, List.of(broken)));
        assertTrue(thrown.getMessage().contains("BOMB"), thrown.getMessage());
        assertFalse(thrown.getMessage().contains("weight of zero"), thrown.getMessage());
    }

    @Test
    void aZeroWeightOnAnImpossibleColourIsStillRejected() {
        // A zero weight means "never drawn", so a BOMB: 0 would have been harmless - and the
        // monolith's map would not have admitted it at all. Rejecting it keeps the guard a property
        // of the KEY rather than of the weight, which is the monolith's rule.
        Field broken = new Field("harmless-looking", 0, 0, FieldColor.WHITE,
                Map.of(PollenColor.WHITE, 100.0, PollenColor.FLAME, 0.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(TestWorldIds.NAMED, List.of(broken)));
        assertTrue(thrown.getMessage().contains("FLAME"), thrown.getMessage());
    }

    @Test
    void everyShippedShapeOfWeightMapStillExpands() {
        // The restriction must not have cost a single field. FIVE discs at radius 2, each at its own
        // x so they cannot collide - two fields sharing a mid is F11, a separate pre-existing defect
        // - is 65 flowers, and every one of them is WHITE, RED or BLUE.
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(
                weighted("white-only", 0, Map.of(PollenColor.WHITE, 100.0)),
                weighted("red-only", 400, Map.of(PollenColor.RED, 100.0)),
                weighted("blue-only", 800, Map.of(PollenColor.BLUE, 100.0)),
                weighted("all-three", 1200, Map.of(PollenColor.WHITE, 68.0, PollenColor.RED, 17.0,
                        PollenColor.BLUE, 15.0)),
                weighted("one-zeroed", 1600, Map.of(PollenColor.WHITE, 100.0,
                        PollenColor.BLUE, 0.0))));

        assertEquals(5 * 13, service.getFlowerBlocks().size());
        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertTrue(FieldService.FLOWER_COLOURS.contains(flower.getColor()),
                    flower.getField() + " planted a " + flower.getColor() + " flower");
        }
    }

    private static Field weighted(String name, double x, Map<PollenColor, Double> weights) {
        return new Field(name, 0, 0, FieldColor.WHITE, weights,
                new FieldArea(WORLD, new V3(x, 64, 0), 2, 0));
    }

    // ---------------------------------------------------------------- one clock

    /**
     * A regrowth cycle is decided and stamped by <b>one</b> number — the sweep's argument.
     *
     * <p>The defect this pins: {@code regrow(long now)} compared {@code now} against
     * {@code getNextIncrease()} and then called {@code flower.increase()}, which read a wall clock
     * of its own for {@code lastIncrease}. Two clocks, so a sweep could decide at {@code T} and
     * record {@code T'} with no relation to it — and the only way to pin the pair in a test was to
     * set {@code TimeUtil.currentTimeMillis}, a {@code public static} in the frozen {@code commons}
     * module, for one of the two and not the other.
     *
     * <p>{@link TimeUtil#currentTimeMillis} is deliberately poisoned to a value no argument below
     * uses. If the stamp came from the wall clock the assertions would read the poison, so this
     * cannot pass by coincidence — which is exactly the shape the old test could not have.
     */
    @Test
    void aRegrowthSweepStampsItsOwnClockAndIgnoresTheWallClock() {
        TimeUtil.currentTimeMillis = 777_000_000L;
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));
        FlowerBlock flower = service.getFlowerBlock(location(0, 64, 0));

        assertEquals(13, service.regrow(1_000_000L), "every block in the field grew");
        assertEquals(1_000_000L, flower.getLastIncrease(),
                "the stamp is the sweep's own argument, not TimeUtil.millis() - which is pinned at "
                        + "777000000 by this test and would be visible here if it were read");

        assertEquals(0, service.regrow(1_000_000L + FlowerBlock.INCREASE_PERIOD - 1),
                "and the next deadline is measured from that stamp, not from the wall clock");
        assertEquals(13, service.regrow(1_000_000L + FlowerBlock.INCREASE_PERIOD));
        assertEquals(1_000_000L + FlowerBlock.INCREASE_PERIOD, flower.getLastIncrease());
    }

    /**
     * The no-argument {@code increase()} is the one reader of {@link TimeUtil#millis()} left in this
     * package, and it exists for the sprinkler's sake rather than the sweep's.
     *
     * <p>Pinned reflectively because there is no behavioural way to see it: a reader cannot tell from
     * the outside which of the two overloads a caller chose, and a test that did not know would pass
     * either way. What this protects is the next reader — the one who greps for {@code TimeUtil} in
     * {@code field/} to find out where the wall clock still enters, and finds exactly one line.
     */
    @Test
    void theWallClockIsReadInExactlyOnePlaceInThisPackage() throws Exception {
        long readers = 0;
        for (java.lang.reflect.Method method : FlowerBlock.class.getDeclaredMethods()) {
            if (method.getReturnType() == void.class && method.getParameterCount() == 0
                    && method.getName().equals("increase")) {
                readers++;
            }
        }
        assertEquals(1, readers, "FlowerBlock.increase() (no argument) is the one form that still "
                + "reads TimeUtil, for the sprinkler and any other caller with no sweep clock");

        // And the sweep's form takes its clock, so it cannot.
        long withClock = 0;
        for (java.lang.reflect.Method method : FlowerBlock.class.getDeclaredMethods()) {
            if (method.getReturnType() == void.class && method.getName().equals("increaseAt")
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == long.class) {
                withClock++;
            }
        }
        assertEquals(1, withClock, "and FlowerBlock.increaseAt(long) is the sweep's, which takes the "
                + "clock it is given - the overload is deliberately NOT named increase(long), which "
                + "would have sat beside increase(double) and silently rebound increase(5)");
    }

    // ---------------------------------------------------------------- the picker migration

    /**
     * {@link FieldService} draws through simulator-core's {@link
     * dev.matswuuu.simulator.util.WeightedRandomPicker}, and through nothing else.
     *
     * <p>Source-text rather than reflective, because the claim is about the <em>type</em> a file
     * mentions and {@code getDeclaredFields()} cannot see a local variable's type. The check is
     * exact-needle on the file rather than {@code contains("ProbabilityMap")}, because this file's
     * javadoc legitimately names the class it replaced and a bare substring would fail on the
     * explanation rather than on the usage.
     */
    @Test
    void theFieldServiceDrawsThroughTheWeightedPickerAndNotTheOldMap() throws Exception {
        String source = readFieldServiceSource();

        for (String line : source.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("*") || trimmed.startsWith("//") || trimmed.startsWith("/*")) {
                continue;
            }
            assertFalse(trimmed.contains("ProbabilityMap"),
                    "no line of executable code in FieldService may name ProbabilityMap any more: "
                            + trimmed);
        }
        assertTrue(source.contains("WeightedRandomPicker"),
                "and the picker's own type is named, so the two cannot trade places unnoticed");
    }

    /**
     * The file itself, from whichever of the two roots the test JVM was started in — the same
     * {@code List.of("", "plugin/")} probe every wiring test in this repository uses, because Gradle
     * sets the working directory to the module while an IDE may not.
     */
    private static String readFieldServiceSource() {
        for (String root : List.of("", "plugin/")) {
            Path path = Path.of(root, "src/main/java/dev/matswuuu/simulator/beeswarm/field/"
                    + "FieldService.java");
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (java.io.IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find FieldService.java under the module or the "
                + "repository root. This test reads the tree from disk because the file's TEXT is the "
                + "claim; if the class moved, fix the path here rather than skipping the assertion.");
    }

    @Test
    void twoFieldsWithTheSameNameAreRejected() {
        Field one = field("same", 0, FieldColor.WHITE);
        Field two = field("same", 5, FieldColor.RED);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(TestWorldIds.NAMED, List.of(one, two)));
        assertTrue(thrown.getMessage().contains("'same'"), thrown.getMessage());
    }

    /**
     * The sweep writes two fields on every flower, and nothing at runtime stops it being called from
     * the wrong thread. {@code volatile} is the damage control: {@code value} is a {@code double},
     * and a {@code double} read is not atomic on the JVM, so without it a wrong call could read a
     * torn value rather than a stale one.
     *
     * <p>Reflective because there is no behavioural way to observe the modifier, and a behavioural
     * test that passed either way is what let the javadoc invite the wrong call in the first place.
     */
    @Test
    void theFieldsRegrowWritesAreVolatile() throws NoSuchFieldException {
        assertTrue(Modifier.isVolatile(FlowerBlock.class.getDeclaredField("value").getModifiers()),
                "value");
        assertTrue(Modifier.isVolatile(FlowerBlock.class.getDeclaredField("lastIncrease").getModifiers()),
                "lastIncrease");
    }

    // ---------------------------------------------------------------- emptiness
    @Test
    void aServiceOverNoFieldsIsUsableAndEmpty() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of());

        assertTrue(service.getFields().isEmpty());
        assertTrue(service.getFlowerBlocks().isEmpty());
        assertNull(service.getField("anything"));
        assertNull(service.getFlowerBlock(location(0, 64, 0)));
        assertEquals(0, service.regrow(Long.MAX_VALUE));
    }

    @Test
    void aCollapsedFlowerIsStillFoundButHasNoFlower() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(field("sunflower", 0, FieldColor.WHITE)));
        FlowerBlock flower = service.getFlowerBlock(location(0, 64, 0));

        flower.setValue(0);

        assertSame(flower, service.getFlowerBlock(location(0, 64, 0)),
                "an emptied flower is still a position in the field");
        assertFalse(flower.hasFlower(), "but it holds nothing, and is not collectable");
    }

}
