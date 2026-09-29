package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.fieldService;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.gooFlower;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.managerOver;
import static dev.matswuuu.simulator.beeswarm.user.PollenFixtures.player;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * That {@link PollenManager} reads stats without damaging them.
 *
 * <p>{@code SimulatorPlayer.getStatValue} does not return a copy — the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar's bytecode is a
 * {@code statValueCache.get(name)} followed by {@code areturn} on the cached {@code BigNumber}
 * itself — and {@link dev.matswuuu.simulator.number.BigNumber}'s {@code multiply}, {@code add} and
 * friends return {@code this} after mutating it. A single {@code getStatValue(name).multiply(x)}
 * would therefore multiply the player's stat cache, and every later read of that name for the rest
 * of the session would return the multiplied value. A collection happens many times per second per
 * bee, so that is not a slow drift: it is exponential.
 *
 * <p>{@code CalculationUtil.crit} is the one place in this path that does arithmetic on a stat value
 * rather than reading it, and it copies before multiplying for the same reason;
 * {@code CalculationUtilTest.critAddsValueTimesPowerNotTwiceIt} is its arithmetic.
 */
class PollenManagerCacheTest {

    private static final double EPSILON = 1e-9;

    private static final String FIRST = "FIRST_RATE";
    private static final String SECOND = "SECOND_RATE";

    /** Every rate a collection reads, so the assertion below covers the whole chain and not one leg. */
    private static final Map<String, Double> RATES = Map.ofEntries(
            Map.entry(BeeStatNames.INSTANT_CONVERSION, 0.25),
            Map.entry(BeeStatNames.instantConversion(PollenColor.WHITE), 0.5),
            Map.entry(BeeStatNames.instantConversion(PollenColor.RED), 0.125),
            Map.entry(BeeStatNames.GOO, 1.4),
            Map.entry(BeeStatNames.GOO_CONVERSION, 0.2),
            Map.entry(BeeStatNames.HONEY_PER_POLLEN, 1.5),
            Map.entry(BeeStatNames.POLLEN, 2.0),
            Map.entry(BeeStatNames.pollen(PollenColor.WHITE), 3.0),
            Map.entry(BeeStatNames.CRITICAL_POWER, 4.0),
            Map.entry(BeeStatNames.SUPER_CRITICAL_POWER, 5.0),
            // Two per-call instant stats, which the chain reads on every collection too.
            Map.entry(FIRST, 0.3),
            Map.entry(SECOND, 0.6));

    private static final List<String> RATE_NAMES = List.of(
            BeeStatNames.INSTANT_CONVERSION,
            BeeStatNames.instantConversion(PollenColor.WHITE),
            BeeStatNames.instantConversion(PollenColor.RED),
            BeeStatNames.GOO,
            BeeStatNames.GOO_CONVERSION,
            BeeStatNames.HONEY_PER_POLLEN,
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.CRITICAL_POWER,
            BeeStatNames.SUPER_CRITICAL_POWER,
            FIRST,
            SECOND);

    /**
     * Ten collections in a row, and every rate the player owns afterwards is exactly what it was
     * before. Without {@code toDouble()} somewhere in the read path, each of the ten would have
     * multiplied ten of these numbers and the failure would be an order of magnitude, not a rounding
     * difference.
     */
    @Test
    void collectingRepeatedlyDoesNotCorruptAnyRate() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer player = player(RATES);
        PollenManager manager = managerOver(service);

        for (int i = 0; i < 10; i++) {
            FlowerBlock flower = i % 2 == 0
                    ? PollenFixtures.flower(service)
                    : gooFlower(service);
            flower.setValue(FlowerBlock.MAX_VALUE);
            manager.collectPollen(player, flower, PollenSource.BEE,
                    PollenCalculation.fixed(100.0).withInstantStats(FIRST, SECOND));
        }

        for (String name : RATE_NAMES) {
            assertEquals(RATES.get(name), player.getStatValue(name).toDouble(), EPSILON,
                    "reading " + name + " mutated the player's stat cache");
        }
    }

    /**
     * The same, with the per-call overrides in play: those are read through the same
     * {@code getStat} and add on top of a cached value, so they are the second way the cache could
     * be damaged.
     */
    @Test
    void aPerCallOverrideDoesNotCorruptTheRateItOverrides() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer player = player(RATES);
        PollenManager manager = managerOver(service);

        for (int i = 0; i < 5; i++) {
            FlowerBlock flower = PollenFixtures.flower(service);
            flower.setValue(FlowerBlock.MAX_VALUE);
            manager.collectPollen(player, flower, PollenSource.BEE,
                    PollenCalculation.fixed(10.0)
                            .withStats(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.5F)));
        }

        assertEquals(0.25, player.getStatValue(BeeStatNames.INSTANT_CONVERSION).toDouble(), EPSILON);
        assertEquals(1.5, player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).toDouble(), EPSILON);
    }

    /**
     * Two collections at the same rates pay the same amount, which is the observable consequence of
     * the cache being intact. If any read mutated it, the second collection's rates would be the
     * first one's multiplied rates and the two would not match.
     */
    @Test
    void twoCollectionsAtTheSameRatesPayTheSame() {
        FieldService service = fieldService(0, FieldColor.WHITE);
        BeeSwarmPlayer player = player(RATES);
        PollenManager manager = managerOver(service);

        CollectedPollenData first = collectOnce(manager, service, player);
        CollectedPollenData second = collectOnce(manager, service, player);

        assertEquals(first.honey(), second.honey(), EPSILON);
        assertEquals(first.pollen(), second.pollen(), EPSILON);
    }

    /**
     * The cache really is shared, so this is not a vacuous property: two reads of the same name
     * return the same instance, which is precisely why they must not be multiplied in place.
     */
    @Test
    void thePlatformHandsOutTheCachedInstanceAndNotACopy() {
        BeeSwarmPlayer player = player(RATES);

        assertSame(player.getStatValue(BeeStatNames.INSTANT_CONVERSION),
                player.getStatValue(BeeStatNames.INSTANT_CONVERSION),
                "if this ever stops being true the toDouble() calls in PollenManager become "
                        + "paranoia, and the tests above become the only guard left");
    }

    private static CollectedPollenData collectOnce(PollenManager manager,
                                                   FieldService service,
                                                   BeeSwarmPlayer player) {
        FlowerBlock flower = PollenFixtures.flower(service);
        flower.setValue(FlowerBlock.MAX_VALUE);
        return manager.collectPollen(player, flower, PollenSource.BEE,
                PollenCalculation.fixed(100.0).withInstantStats(FIRST, SECOND));
    }

}
