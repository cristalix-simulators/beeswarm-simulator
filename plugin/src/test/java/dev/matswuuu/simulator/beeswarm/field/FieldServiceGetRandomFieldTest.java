package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link FieldService#getRandomField}, the pick the structure booster and the sprout summoner both
 * need.
 *
 * <h2>The five filters, and the one that used to be a crash</h2>
 *
 * <p>The monolith's {@code getRandomField} filtered in a fixed order — excluded, then
 * {@code INFINITIVE}, then the bee gate, then the colour — and drew through
 * {@code RandomUtil.getRandomElement}, which is {@code list.get(RANDOM.nextInt(list.size()))}. On an
 * empty list {@code nextInt(0)} returns {@code 0} and {@code get(0)} throws.
 *
 * <p><b>That empty list is reachable with the shipped {@code configs/field.yml}.</b> The file has no
 * {@code fieldColor: BLUE} field at all, so {@code booster-blue} always produced one, and
 * {@code strawberry} — the only RED field — is gated at five bees, so a RED booster threw for any
 * player under five too. In the monolith that was an {@code IndexOutOfBoundsException} out of a
 * Bukkit right-click handler. Here it is {@code null}.
 *
 * <h2>The Random is injected, which is the only reason the winner is assertable</h2>
 *
 * <p>The monolith drew through a static utility holding a private {@code Random}, so a test could
 * only have asserted "one of the candidates came back". With a seeded {@link Random} the exact field
 * is a fact, and {@link #theSeedDecidesTheWinnerAndTheSameSeedAlwaysGivesTheSameField()} pins that
 * the door works in both directions.
 */
class FieldServiceGetRandomFieldTest {

    private static final double EPSILON = 1e-9;
    private static final String WORLD = "world";

    /** The shipped catalogue's four colours, plus the two the monolith had and this file omits. */
    private static Field field(String name, FieldColor color, int beesRequired) {
        return new Field(name, beesRequired, 1, color,
                Map.of(PollenColor.RED, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));
    }

    private static FieldService service(Random random) {
        return new FieldService(TestWorldIds.NAMED, List.of(
                field("sunflower", FieldColor.WHITE, 0),
                field("dandelion", FieldColor.WHITE, 0),
                field("strawberry", FieldColor.RED, 5),
                field("blueberry", FieldColor.BLUE, 0),
                field("ant", FieldColor.INFINITIVE, 20)), random);
    }

    private static Set<String> namesDrawn(FieldService service, FieldColor color, int bees,
                                          int presses) {
        Set<String> drawn = new LinkedHashSet<>();
        for (int press = 0; press < presses; press++) {
            Field field = service.getRandomField(color, bees);
            assertNotNull(field, "colour " + color + " at " + bees + " bees has candidates here");
            drawn.add(field.getName());
        }
        return drawn;
    }

    @Test
    void aColourDrawsOnlyItsOwnFields() {
        FieldService service = service(new Random(1));

        assertEquals(Set.of("blueberry"), namesDrawn(service, FieldColor.BLUE, 0, 50));
        assertEquals(Set.of("strawberry"), namesDrawn(service, FieldColor.RED, 5, 50));
        assertEquals(Set.of("sunflower", "dandelion"), namesDrawn(service, FieldColor.WHITE, 0, 200));
    }

    @Test
    void anyDrawsEveryColourButNeverTheInfinitiveOne() {
        // The INFINITIVE filter is unconditional and comes BEFORE the gate, so a player with fifty
        // bees and ANY asked for still cannot get the ant field.
        FieldService service = service(new Random(2));

        Set<String> drawn = namesDrawn(service, FieldColor.ANY, 50, 500);

        assertEquals(Set.of("sunflower", "dandelion", "strawberry", "blueberry"), drawn);
        assertFalse(drawn.contains("ant"), "an INFINITIVE field is never a candidate");
    }

    @Test
    void theBeeGateExcludesRatherThanIncludes() {
        FieldService service = service(new Random(3));

        assertEquals(Set.of("sunflower", "dandelion", "blueberry"),
                namesDrawn(service, FieldColor.ANY, 0, 300),
                "with zero bees only the ungated fields are candidates");
        assertEquals(Set.of(), namesDrawnAllowingNull(service, FieldColor.RED, 4, 20),
                "one bee short of the gate is still short, and the empty result is null rather "
                        + "than a throw");
        assertEquals(Set.of("strawberry"), namesDrawn(service, FieldColor.RED, 5, 20),
                "and exactly at the gate it opens");
    }

    @Test
    void aColourWithNoFieldIsNullAndNotAnIndexOutOfBounds() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(
                field("sunflower", FieldColor.WHITE, 0),
                field("strawberry", FieldColor.RED, 5)), new Random(4));

        assertNull(service.getRandomField(FieldColor.BLUE, 50),
                "no BLUE field exists, and the monolith's RandomUtil.getRandomElement would have "
                        + "thrown IndexOutOfBoundsException right here");
    }

    @Test
    void noCandidateAtAllIsNullRatherThanAThrow() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(
                field("strawberry", FieldColor.RED, 5)), new Random(5));

        assertNull(service.getRandomField(FieldColor.RED, 0));
        assertNull(service.getRandomField(FieldColor.BLUE, 0));
        assertNotNull(service.getRandomField(FieldColor.RED, 5));
    }

    @Test
    void theExceptVarargsAreSkipped() {
        FieldService service = service(new Random(6));
        Field sunflower = service.getField("sunflower");
        Field dandelion = service.getField("dandelion");

        for (int press = 0; press < 50; press++) {
            Field drawn = service.getRandomField(FieldColor.WHITE, 0, sunflower);
            assertNotNull(drawn);
            assertSame(dandelion, drawn, "WHITE has exactly two fields and one is excluded");
        }
    }

    @Test
    void excludingBothOfTheOnlyTwoLeavesNullRatherThanThrowing() {
        FieldService service = service(new Random(7));

        assertNull(service.getRandomField(FieldColor.WHITE, 0,
                service.getField("sunflower"), service.getField("dandelion")));
    }

    @Test
    void theSeedDecidesTheWinnerAndTheSameSeedAlwaysGivesTheSameField() {
        // The door, both ways. Without an injected Random the only honest assertion would have been
        // "the result is one of the candidates", which a filter bug would also satisfy.
        Field first = service(new Random(1234)).getRandomField(FieldColor.ANY, 50);
        Field second = service(new Random(1234)).getRandomField(FieldColor.ANY, 50);
        assertNotNull(first);
        assertEquals(first.getName(), second.getName(),
                "the same seed must reach the same winner - two services hold two distinct Field "
                        + "instances, so this compares names rather than identity");

        List<String> many = new ArrayList<>();
        FieldService unseeded = service(new Random());
        for (int press = 0; press < 300; press++) {
            many.add(unseeded.getRandomField(FieldColor.ANY, 50).getName());
        }
        assertTrue(many.size() > 1, "an unseeded Random must not be a constant: " + many);
    }

    @Test
    void getOpenFieldsAndGetRandomFieldAgreeOnTheGate() {
        // Two readers of the same predicate. A port that moved the gate check between them would make
        // a booster boost a field the collection funnel refuses.
        FieldService service = service(new Random(8));

        for (int bees = 0; bees <= 25; bees++) {
            Set<String> open = new LinkedHashSet<>();
            service.getOpenFields(bees).forEach(field -> open.add(field.getName()));
            Set<String> drawn = namesDrawnAllowingNull(service, FieldColor.ANY, bees, 100);
            assertTrue(open.containsAll(drawn),
                    "at " + bees + " bees the draw reached " + drawn + " which is not within "
                            + open + "; the INFINITIVE field is the one legitimate difference");
            assertFalse(drawn.contains("ant"),
                    "getOpenFields includes the ant field at 20+ bees and getRandomField must not");
        }
    }

    private static Set<String> namesDrawnAllowingNull(FieldService service, FieldColor color,
                                                      int bees, int presses) {
        Set<String> drawn = new LinkedHashSet<>();
        for (int press = 0; press < presses; press++) {
            Field field = service.getRandomField(color, bees);
            if (field != null) {
                drawn.add(field.getName());
            }
        }
        return drawn;
    }

    @Test
    void anUnseededConstructorStillWorksAndTheExistingSeamsAreUntouched() {
        // The two pre-existing constructors must keep compiling and behaving, because a dozen tests
        // use them; this is the assertion that they were not narrowed by the addition.
        FieldService fromCollection = new FieldService(TestWorldIds.NAMED, List.of(field("a", FieldColor.RED, 0)));
        assertEquals(1, fromCollection.getFields().size());
        assertNotNull(fromCollection.getRandomField(FieldColor.RED, 0));

        // Two fields with one name must still be rejected by the constructor the existing tests use,
        // so the addition of the Random overload cannot have narrowed or reordered that guard.
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> new FieldService(TestWorldIds.NAMED, List.of(
                        field("dup", FieldColor.RED, 0), field("dup", FieldColor.BLUE, 0))));
        assertTrue(thrown.getMessage().contains("Two fields are named 'dup'"),
                "the duplicate-name guard is unchanged: " + thrown.getMessage());
    }
}