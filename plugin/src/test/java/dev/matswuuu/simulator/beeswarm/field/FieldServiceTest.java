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
import java.util.List;
import java.util.Map;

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
 */
class FieldServiceTest {

    private static final String WORLD = "test-world";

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
        World world = mock(World.class);
        when(world.getName()).thenReturn(worldName);
        return new Location(world, x, y, z);
    }

    // ---------------------------------------------------------------- expansion

    @Test
    void everyBlockOfTheAreaBecomesAFlower() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertEquals(13, service.getField("sunflower").getFlowers().size(),
                "a radius-2 disc at height 0 is 13 blocks, not a 5x5 square");
        assertEquals(13, service.getFlowerBlocks().size());
    }

    @Test
    void theAreaIsCentredOnTheBlocksMid() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNotNull(service.getFlowerBlock(location(0, 64, 0)), "the centre block");
        assertNotNull(service.getFlowerBlock(location(-2, 64, 0)), "a block exactly on the radius");
        assertNotNull(service.getFlowerBlock(location(1, 64, 1)), "x^2 + z^2 == 2, inside");
        assertNull(service.getFlowerBlock(location(2, 64, 1)), "x^2 + z^2 == 5, outside");
        assertNull(service.getFlowerBlock(location(0, 65, 0)), "one layer up: the area has height 0");
    }

    @Test
    void aLocationFloorsToItsBlock() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));

        // The monolith's Location.toBlockKey() floored too, so a click at the top of a flower block
        // found that block and a click at -0.2 found the block at -1.
        assertNotNull(service.getFlowerBlock(location(0.5, 64.9, 0.5)));
        assertNotNull(service.getFlowerBlock(location(-0.2, 64.0, -0.2)));
    }

    @Test
    void aBlockInNoFieldIsNull() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNull(service.getFlowerBlock(location(500, 64, 500)));
        assertNull(service.getFlowerBlock((Location) null));
        assertNull(service.getFlowerBlock((org.bukkit.block.Block) null));
    }

    @Test
    void theSameCoordinatesInAnotherWorldAreNotTheSameFlower() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));

        assertNotNull(service.getFlowerBlock(location(0, 64, 0)));
        assertNull(service.getFlowerBlock(elsewhere(0, 64, 0)),
                "the world is part of the key, exactly as the monolith's LocationKey(worldHash, ...) was");
    }

    @Test
    void anInfinitiveFieldIsMadeOfInfinitiveFlowers() {
        FieldService service = new FieldService(List.of(field("ant", 20, FieldColor.INFINITIVE)));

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
        FieldService low = new FieldService(List.of(field("a", 0, FieldColor.WHITE, 0,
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
        FieldService mixed = new FieldService(List.of(field("b", 0, FieldColor.WHITE,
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
        FieldService service = new FieldService(List.of(onlyRed));

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertEquals(PollenColor.RED, flower.getColor(),
                    "a colour with weight 0 must never be drawn");
        }
    }

    // ---------------------------------------------------------------- lookup

    @Test
    void aFlowerResolvesToItsField() {
        Field sunflower = field("sunflower", 0, FieldColor.WHITE);
        FieldService service = new FieldService(List.of(sunflower));

        assertSame(sunflower, service.getField(service.getFlowerBlock(location(0, 64, 0))));
        assertNull(service.getField((FlowerBlock) null), "the monolith's null guard, kept");
        assertNull(service.getField((Location) null));
        assertNull(service.getField("no-such-field"));
    }

    @Test
    void theBeeGateIsInclusive() {
        FieldService service = new FieldService(List.of(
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
        FieldService service = new FieldService(List.of(field("full", 0, FieldColor.WHITE,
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
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));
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
        FieldService service = new FieldService(List.of(field("a", 0, FieldColor.WHITE, 0,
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
                () -> new FieldService(List.of(broken)));
        assertTrue(thrown.getMessage().contains("'ghost'"), thrown.getMessage());
    }

    @Test
    void twoFieldsWithTheSameNameAreRejected() {
        Field one = field("same", 0, FieldColor.WHITE);
        Field two = field("same", 5, FieldColor.RED);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(List.of(one, two)));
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
        FieldService service = new FieldService(List.of());

        assertTrue(service.getFields().isEmpty());
        assertTrue(service.getFlowerBlocks().isEmpty());
        assertNull(service.getField("anything"));
        assertNull(service.getFlowerBlock(location(0, 64, 0)));
        assertEquals(0, service.regrow(Long.MAX_VALUE));
    }

    @Test
    void aCollapsedFlowerIsStillFoundButHasNoFlower() {
        FieldService service = new FieldService(List.of(field("sunflower", 0, FieldColor.WHITE)));
        FlowerBlock flower = service.getFlowerBlock(location(0, 64, 0));

        flower.setValue(0);

        assertSame(flower, service.getFlowerBlock(location(0, 64, 0)),
                "an emptied flower is still a position in the field");
        assertFalse(flower.hasFlower(), "but it holds nothing, and is not collectable");
    }

}
