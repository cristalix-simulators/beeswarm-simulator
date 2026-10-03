package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/field.yml}, bound by the real {@code ConfigurationService} and then
 * handed to a real {@link FieldService}.
 *
 * <p>{@code ConfigResourcesTest} proves the prefix <em>binds</em>. It does not check a single value:
 * it asserts that a prefix throws or does not, so a field that bound with its radius silently
 * dropped, or with a colour map that lost a weight, would pass it. This class asserts the
 * <b>values</b>, against the shipped file, by name — which is the only thing that catches a key
 * renamed in the bean, a mistyped number, or a weight deleted from the YAML.
 *
 * <p>An earlier version of this class asserted only that {@code mid} was non-null. That could not
 * fail: {@code mid} defaults to {@code new V3()} and {@code toArea()} always constructs one, so the
 * whole class stayed green with every value wrong. If an assertion here does not name a field and
 * a number, it is not checking anything — do not add one back.
 *
 * <p><b>All sixteen of the monolith's fields ship</b> (Task 43 closed the twelve-field deferral), so
 * every table below is keyed on all sixteen names. Four of these assertions used to pin four
 * fields and say so out loud; a count of four survived twelve renames, so they are now
 * name-keyed tables and a derived rule instead. {@code migrate_configs.py --check}'s
 * {@code check_fields} asserts the same numbers from the other side, and this class exists so they
 * are pinned by the Java build as well — {@code --check} is a separate command that CI has to
 * remember to run.
 *
 * <p>No platform mixins are registered on the mapper. {@code FieldDefinition} holds enums, a
 * {@code V3}, a map and primitives, and none of those need the platform's mixins — if that stops
 * being true this test fails and names the prefix, which is the outcome to want.
 */
class FieldConfigTest {

    private static final double EPSILON = 1e-9;

    /** The blocks in a radius-8 disc at height 0 — the count of integer (x, z) with x^2 + z^2 <= 64. */
    private static final int RADIUS_8_POSITIONS = 197;

    /**
     * The monolith's sixteen field names, in its declaration order.
     *
     * <p>Transcribed from {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/world/field.yml},
     * which is also where every number below comes from. Order is a claim of its own:
     * {@code FieldService} iterates its fields in declaration order, so {@code getRandomField}'s
     * candidate list is in this order and a seeded draw's outcome depends on it.
     */
    private static final List<String> MONOLITH_FIELDS = List.of(
            "sunflower", "dandelion", "mushroom", "blueflower", "clover", "strawberry", "spider",
            "bamboo", "pineapple", "stump", "cactus", "pumpkin", "pinetree", "rose", "ant",
            "mountain");

    /** {@code beesRequired} — the gate {@code PollenManager} refuses collection below. */
    private static final Map<String, Integer> MONOLITH_GATES = Map.ofEntries(
            Map.entry("sunflower", 0), Map.entry("dandelion", 0), Map.entry("mushroom", 0),
            Map.entry("blueflower", 0), Map.entry("clover", 0), Map.entry("strawberry", 5),
            Map.entry("spider", 5), Map.entry("bamboo", 5), Map.entry("pineapple", 10),
            Map.entry("stump", 10), Map.entry("cactus", 15), Map.entry("pumpkin", 15),
            Map.entry("pinetree", 15), Map.entry("rose", 15), Map.entry("ant", 20),
            Map.entry("mountain", 25));

    /** {@code value} — the highest growth stage a flower in the field may start at. */
    private static final Map<String, Integer> MONOLITH_STAGE_CAPS = Map.ofEntries(
            Map.entry("sunflower", 0), Map.entry("dandelion", 0), Map.entry("mushroom", 0),
            Map.entry("blueflower", 0), Map.entry("clover", 0), Map.entry("strawberry", 1),
            Map.entry("spider", 1), Map.entry("bamboo", 1), Map.entry("pineapple", 2),
            Map.entry("stump", 2), Map.entry("cactus", 2), Map.entry("pumpkin", 2),
            Map.entry("pinetree", 2), Map.entry("rose", 2), Map.entry("ant", 1),
            Map.entry("mountain", 2));

    /** {@code fieldColor} — the kind of field, which is what a structure booster filters on. */
    private static final Map<String, FieldColor> MONOLITH_FIELD_COLOURS = Map.ofEntries(
            Map.entry("sunflower", FieldColor.WHITE), Map.entry("dandelion", FieldColor.WHITE),
            Map.entry("mushroom", FieldColor.RED), Map.entry("blueflower", FieldColor.BLUE),
            Map.entry("clover", FieldColor.WHITE), Map.entry("strawberry", FieldColor.RED),
            Map.entry("spider", FieldColor.WHITE), Map.entry("bamboo", FieldColor.BLUE),
            Map.entry("pineapple", FieldColor.WHITE), Map.entry("stump", FieldColor.BLUE),
            Map.entry("cactus", FieldColor.WHITE), Map.entry("pumpkin", FieldColor.WHITE),
            Map.entry("pinetree", FieldColor.BLUE), Map.entry("rose", FieldColor.RED),
            Map.entry("ant", FieldColor.INFINITIVE), Map.entry("mountain", FieldColor.WHITE));

    /**
     * {@code colors} — raw weights, not percentages, and not renormalised.
     *
     * <p>{@code dandelion} sums to 91 and {@code ant} to 82; every other field happens to sum to
     * 100. A zero means "never draws this colour", and {@link ProbabilityMap} skips non-positive
     * weights rather than dividing by a total. Nine weights are zero, across eight fields.
     */
    private static final Map<String, Map<PollenColor, Double>> MONOLITH_WEIGHTS = Map.ofEntries(
            Map.entry("sunflower", weights(68, 17, 15)), Map.entry("dandelion", weights(85, 1, 5)),
            Map.entry("mushroom", weights(31, 69, 0)), Map.entry("blueflower", weights(27, 0, 73)),
            Map.entry("clover", weights(32, 35, 33)), Map.entry("strawberry", weights(31, 69, 0)),
            Map.entry("spider", weights(100, 0, 0)), Map.entry("bamboo", weights(25, 0, 75)),
            Map.entry("pineapple", weights(89, 6, 5)), Map.entry("stump", weights(19, 6, 75)),
            Map.entry("cactus", weights(7, 43, 50)), Map.entry("pumpkin", weights(57, 22, 21)),
            Map.entry("pinetree", weights(16, 0, 84)), Map.entry("rose", weights(18, 82, 0)),
            Map.entry("ant", weights(2, 35, 45)), Map.entry("mountain", weights(0, 49, 51)));

    private static Map<PollenColor, Double> weights(double white, double red, double blue) {
        Map<PollenColor, Double> weights = new LinkedHashMap<>();
        weights.put(PollenColor.WHITE, white);
        weights.put(PollenColor.RED, red);
        weights.put(PollenColor.BLUE, blue);
        return Collections.unmodifiableMap(weights);
    }

    /** A live supplier for the shipped {@code simulator.beeswarm.field}, exactly as the module holds it. */
    private static ConfigSupplier<FieldConfig> shippedSupplier() {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService configuration = new ConfigurationService(new JsonMapper(), registry);
        configuration.registerProvider(new ClasspathConfigProvider("configs", registry));
        configuration.setProfiles("dev");
        ConfigSupplier<FieldConfig> supplier =
                configuration.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
        configuration.reload();
        assertNotNull(supplier.get(), "simulator.beeswarm.field did not bind");
        return supplier;
    }

    /** The bound {@code simulator.beeswarm.field}, straight from the classpath. */
    private static FieldConfig shippedConfig() {
        return shippedSupplier().get();
    }

    /** The built fields' names, in the order {@link FieldService} holds them. */
    private static List<String> namesOf(Collection<Field> fields) {
        return fields.stream().map(Field::getName).toList();
    }

    /** Every field of the given colour, by name, in declaration order. */
    private static List<String> namesOfColour(Map<String, FieldDefinition> byName, FieldColor colour) {
        return byName.entrySet().stream()
                .filter(entry -> entry.getValue().getFieldColor() == colour)
                .map(Map.Entry::getKey).toList();
    }

    /** The {@code (x, z)} of a shipped midpoint, as a pair so a half-block drift cannot hide. */
    private static List<Double> midXz(FieldDefinition definition) {
        return List.of(definition.getMid().getX(), definition.getMid().getZ());
    }

    private static Map<String, Integer> gatesOf(Map<String, FieldDefinition> byName) {
        return byName.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entry -> entry.getValue().getBeesRequired()));
    }

    private static Map<String, Integer> stageCapsOf(Map<String, FieldDefinition> byName) {
        return byName.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entry -> entry.getValue().getValue()));
    }

    private static Map<String, FieldColor> fieldColoursOf(Map<String, FieldDefinition> byName) {
        return byName.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entry -> entry.getValue().getFieldColor()));
    }

    @Test
    void theShippedConfigBindsTheFields() {
        FieldConfig config = shippedConfig();

        // A count of four - the assertion this replaced - survived twelve renames, twelve reorders
        // and twelve additions. Sixteen names in the monolith's own order is the claim field.yml
        // makes, and it is checked as a LIST because order is load-bearing: FieldService holds the
        // fields in a LinkedHashMap in declaration order, so getRandomField's candidate list is in
        // this order and a seeded draw's outcome follows from it.
        assertEquals(MONOLITH_FIELDS,
                config.getFields().stream().map(FieldDefinition::getName).toList(),
                "field.yml ships all sixteen of the monolith's fields, in its declaration order");
        for (FieldDefinition definition : config.getFields()) {
            assertFalse(definition.getName().isBlank(), "a field with no name");
            assertNotNull(definition.getFieldColor(), definition.getName() + " has no fieldColor");
            assertFalse(definition.getColors().isEmpty(), definition.getName() + " has no colours");
        }
    }

    /**
     * The property {@link BoosterStructureService} needs and nothing used to have: a booster of any
     * colour it can be configured with finds a field.
     *
     * <p>{@code getRandomField} skips {@link FieldColor#INFINITIVE} before it applies the bee gate,
     * so a colour's lowest candidate is the ungated non-INFINITIVE field of that colour — and if
     * there is none, every press of that colour is {@code Outcome.NO_FIELD} for every player at every
     * bee count. That is what {@code booster-blue} was against the four-field catalogue: zero BLUE
     * fields, so {@code null}, so nothing happened and nothing was said. Stated as a property over
     * the whole catalogue rather than as one field's number, because a fifth colour or a raised gate
     * is what would break it.
     */
    @Test
    void everyBoosterColourHasACandidateAtZeroBees() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        Set<FieldColor> reachableAtZeroBees = byName.entrySet().stream()
                .filter(entry -> entry.getValue().getFieldColor() != FieldColor.INFINITIVE)
                .filter(entry -> entry.getValue().getBeesRequired() == 0)
                .map(entry -> entry.getValue().getFieldColor())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        assertEquals(Set.of(FieldColor.RED, FieldColor.BLUE, FieldColor.WHITE),
                reachableAtZeroBees,
                "the three colours BoosterStructureService can be configured with, each with an "
                        + "ungated non-INFINITIVE field, so every booster colour has candidates at "
                        + "every bee count from 0 up");
    }

    @Test
    void theShippedGatesAndStageCapsAreTheMonoliths() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        // beesRequired is the gate PollenManager refuses collection below, and value caps the
        // weighted stage pick. Both are gameplay, so neither may drift from the monolith. All
        // sixteen, by name: the four this used to name were a subsequence of the same two ladders and
        // passing with the other twelve wrong.
        assertEquals(MONOLITH_GATES, gatesOf(byName),
                "the gate ladder is 0/0/0/0/0, 5/5/5, 10/10, 15/15/15/15, 20, 25 in declaration "
                        + "order, and it is the ladder booster-blue and booster-white are read "
                        + "through: getRandomField skips a field whose gate is above the player's "
                        + "bee count");
        assertEquals(MONOLITH_STAGE_CAPS, stageCapsOf(byName),
                "and the stage caps alongside it, which decide whether a field starts at stage 0, 1 "
                        + "or 2 - so 'ant' at 1 is what sets the starting value of every flower in "
                        + "the only INFINITIVE field");
    }

    @Test
    void theShippedFieldColoursAreTheMonoliths() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        assertEquals(MONOLITH_FIELD_COLOURS, fieldColoursOf(byName),
                "a field's kind, which is what a structure booster filters on. All sixteen by name");

        // The four the monolith had, which is the whole of what the twelve-field deferral cost: with
        // none of them shipped, getRandomField(BLUE, ...) returned null and booster-blue was a
        // NO_FIELD for every player at every bee count.
        assertEquals(List.of("blueflower", "bamboo", "stump", "pinetree"),
                namesOfColour(byName, FieldColor.BLUE),
                "the monolith's four BLUE fields, in declaration order");
        assertEquals(0, gatesOf(byName).get("blueflower"),
                "and blueflower's gate is 0, which is the reason a blue booster is reachable for a "
                        + "player who owns no bees at all - the other three open at 5, 10 and 15");

        // INFINITIVE is the only value that does anything at all: it selects InfinitiveFlowerBlock,
        // and getRandomField skips it unconditionally, so no booster colour can ever land on it.
        assertEquals(List.of("ant"), namesOfColour(byName, FieldColor.INFINITIVE),
                "exactly one INFINITIVE field, and it is the one the monolith had");
    }

    /**
     * All sixteen weight maps, the monolith's, by name.
     *
     * <p>There is no rule in these numbers to derive them from — they are per-field constants, and
     * {@code check_fields} in {@code migrate_configs.py} asserts the same table from the monolith
     * side. So they are mirrored here as one name-keyed table rather than forty-eight scattered
     * assertions: the claim is "these are the monolith's weights", and one table makes that claim
     * and its failure message a single object.
     */
    @Test
    void theShippedColourWeightsAreTheMonoliths() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        Map<String, Map<PollenColor, Double>> weights = new LinkedHashMap<>();
        byName.forEach((name, definition) -> weights.put(name, definition.getColors()));

        assertEquals(MONOLITH_WEIGHTS, weights,
                "raw weights and not percentages - dandelion sums to 91 and ant to 82, so nothing "
                        + "may renormalise them - and a zero means this colour is never drawn, which "
                        + "nine of them across eight fields rely on");
    }

    /**
     * The key set and the all-zero guard, which are two properties of all sixteen maps rather than
     * of any one's numbers.
     *
     * <p>{@link PollenColor} also has {@code BOMB}, {@code BEE}, {@code TOOL}, {@code FLAME} and
     * {@code BUBBLE}, and {@code FieldDefinition.colors} is keyed on the whole enum, so a weight on
     * one of those would bind, validate and then never be drawn by anything that reads a flower's
     * colour. No shipped weight uses one; that is latent in the type and this is the assertion that
     * says so.
     */
    @Test
    void everyShippedWeightMapIsWhiteRedAndBlueAndHasADrawableColour() {
        for (FieldDefinition definition : shippedConfig().getFields()) {
            assertEquals(Set.of(PollenColor.WHITE, PollenColor.RED, PollenColor.BLUE),
                    definition.getColors().keySet(),
                    definition.getName() + ": PollenColor also has BOMB, BEE, TOOL, FLAME and BUBBLE, "
                            + "and a weight keyed on one of them would bind and then never be drawn");
            assertTrue(definition.getColors().values().stream().anyMatch(weight -> weight > 0.0),
                    definition.getName() + ": an all-zero map is what makes FieldService's "
                            + "constructor throw, so it is a boot failure naming the field");
        }
    }

    /**
     * The nine zero weights, by field and by colour.
     *
     * <p>A zero weight is the one value in {@code field.yml} that changes behaviour rather than
     * balance — it excludes a colour from a field entirely — and the monolith used it to keep a
     * field thematically single-coloured ({@code spider} and {@code bamboo} never grow anything but
     * white and blue). Nine across eight of the sixteen fields, and {@code mountain}'s {@code WHITE:
     * 0} is the only one that zeroes the colour the field is most about.
     */
    @Test
    void theShippedZeroWeightsAreTheMonolithsNineAcrossEightFields() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        List<String> zeroed = byName.entrySet().stream()
                .flatMap(entry -> entry.getValue().getColors().entrySet().stream()
                        .filter(weight -> weight.getValue() == 0.0)
                        .map(weight -> entry.getKey() + ":" + weight.getKey()))
                .toList();

        assertEquals(List.of("mushroom:BLUE", "blueflower:RED", "strawberry:BLUE", "spider:RED",
                        "spider:BLUE", "bamboo:RED", "pinetree:RED", "rose:BLUE", "mountain:WHITE"),
                zeroed,
                "nine zero weights across eight of the sixteen fields, in declaration order - and "
                        + "note spider twice, which is the monolith's own inconsistency and the "
                        + "reason this is a list of pairs rather than a map of colours");
        assertEquals(8, zeroed.stream().map(pair -> pair.substring(0, pair.indexOf(':'))).distinct()
                .count(), "eight fields, so the count and the field count are separate claims");
    }

    /**
     * The behavioural half of the zero-weight table, over the whole shipped catalogue rather than
     * over one hand-picked field.
     *
     * <p>{@link ProbabilityMap} skips non-positive weights instead of dividing by a total that may
     * be zero, so a weight of 0 must exclude its colour from every draw. Asserting it per field and
     * per zeroed colour covers all nine at once on the config the server actually loads, and it would
     * catch a {@code weights > 0} filter that someone later replaced with a renormalisation.
     */
    @Test
    void noShippedFieldEverDrawsAColourItsWeightsZeroOut() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();
        FieldService service = new FieldService(TestWorldIds.NAMED, shippedSupplier());
        int checked = 0;

        for (Field field : service.getFields()) {
            for (PollenColor zeroed : zeroedColoursOf(byName.get(field.getName()))) {
                assertTrue(field.getFlowers().stream().noneMatch(flower -> flower.getColor() == zeroed),
                        field.getName() + " planted a " + zeroed + " flower although its weight for "
                                + "that colour is 0");
                checked++;
            }
        }

        assertEquals(9, checked,
                "all nine zero weights were checked - a filter bug that returned no colour at all "
                        + "would otherwise make the loop above vacuous");
    }

    private static List<PollenColor> zeroedColoursOf(FieldDefinition definition) {
        return definition.getColors().entrySet().stream()
                .filter(weight -> weight.getValue() == 0.0)
                .map(Map.Entry::getKey).toList();
    }

    @Test
    void strawberryNeverYieldsABlueFlower() {
        // The narrow, hand-wired form of noShippedFieldEverDrawsAColourItsWeightsZeroOut, kept
        // because it pins strawberry's own expansion count and its geometry inline: a weight of 0
        // must exclude the colour, not divide by a total that happens to be 0.
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(new Field("strawberry", 5, 1, FieldColor.RED,
                shippedConfig().getFieldsByName().get("strawberry").getColors(),
                new FieldArea("apiary", new V3(-20, 64, 0), 8, 0))));

        // 197, not 201: the count of integer (x, z) with x^2 + z^2 <= 64. FieldAreaTest owns the
        // expansion arithmetic; the number here is only here to prove the field actually expanded
        // rather than coming out empty, which is what a mistyped `mid` or `radius` would cause.
        assertEquals(RADIUS_8_POSITIONS, service.getField("strawberry").getFlowers().size(),
                "a radius-8 disc at height 0");
        for (FlowerBlock flower : service.getField("strawberry").getFlowers()) {
            assertNotEquals(PollenColor.BLUE, flower.getColor(),
                    "BLUE has weight 0 in strawberry and must never be drawn");
        }
    }

    @Test
    void theShippedGeometryIsThePlaceholderItClaimsToBe() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        // These are the numbers Task 9 chose, not the monolith's, which came from a Wada registry
        // that does not exist here. Pinned so a later edit to field.yml is a deliberate act: replace
        // them with the real apiary layout and this test is the thing that must be updated.
        FieldArea dandelion = byName.get("dandelion").toArea();

        assertEquals("apiary", dandelion.world());
        assertEquals(20.0, dandelion.mid().getX(), EPSILON, "dandelion is the one offset from the origin");
        assertEquals(64.0, dandelion.mid().getY(), EPSILON);
        assertEquals(0.0, dandelion.mid().getZ(), EPSILON);
        assertEquals(8.0, byName.get("dandelion").getRadius(), EPSILON);
        assertEquals(0.0, byName.get("dandelion").getHeight(), EPSILON, "one flower layer, not a slab");

        // The mid is a V3 bound from YAML, so its components are read separately: a bean that took
        // x but not y would otherwise slip past a mid() non-null check.
        FieldArea sunflower = byName.get("sunflower").toArea();
        assertEquals(0.0, sunflower.mid().getX(), EPSILON);
        assertEquals(0.0, sunflower.mid().getZ(), EPSILON);

        // The other twelve are placeholders by the same rule and for the same reason, and one of the
        // two rules that made their addition safe is that they all share the cylinder above: same
        // world, same single flower layer, same radius. Checked over every field rather than over
        // the two named ones, because the point is that there is one shape and sixteen copies of it.
        for (FieldDefinition definition : byName.values()) {
            FieldArea area = definition.toArea();

            assertEquals("apiary", area.world(), definition.getName() + " is in the apiary");
            assertEquals(64.0, area.mid().getY(), EPSILON,
                    definition.getName() + " sits on y 64: a V3 mid defaults to 0 and nothing else "
                            + "raises it");
            assertEquals(8.0, area.radius(), EPSILON, definition.getName() + " is a radius-8 cylinder");
            assertEquals(0.0, area.height(), EPSILON,
                    definition.getName() + " is one flower layer, not a slab");
        }
    }

    /**
     * The twelve midpoints, as the <b>rule</b> {@code field.yml}'s header says they were chosen
     * rather than as thirty-six literals.
     *
     * <p>The monolith read each cylinder out of the Wada world-objects registry, which does not
     * exist here, so these are the one invented part of the file and the header names how: the next
     * free cell of a 20-step grid walked row-major from (-40, -40), skipping the four cells the
     * first four fields already occupy. That rule reproduces all twelve exactly, so it is
     * implemented below and asserted against — which catches a single mistyped coordinate the same
     * way a table of literals would, while also catching the file and the header disagreeing about
     * what was done.
     *
     * <p>It is a placeholder test on purpose. The moment the real apiary layout lands this fails,
     * which is the outcome the header asks for: "replace them with the real apiary layout and this
     * test is the thing that must be updated".
     */
    @Test
    void theShippedMidpointsAreTheGridFieldYmlSaysTheyAre() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        // The four that shipped before the twelve, at the cells the header names and the port left
        // where they were. Two of them are hard-coded elsewhere in this file too - strawberry's
        // (-20, 0) in strawberryNeverYieldsABlueFlower and dandelion's 20 - so a drift is a visible
        // test edit either way.
        Map<String, List<Double>> preExisting = Map.of(
                "sunflower", mid(0.0, 0.0),
                "dandelion", mid(20.0, 0.0),
                "strawberry", mid(-20.0, 0.0),
                "ant", mid(0.0, 40.0));

        for (Map.Entry<String, List<Double>> entry : preExisting.entrySet()) {
            assertEquals(entry.getValue(), midXz(byName.get(entry.getKey())),
                    entry.getKey() + " is one of the four midpoints that predate the other twelve, "
                            + "and the commit that added them left it where it was");
        }

        List<String> added = MONOLITH_FIELDS.stream().filter(name -> !preExisting.containsKey(name))
                .toList();
        List<List<Double>> expected = nextFreeGridCells(preExisting.values(), added.size());

        assertEquals(12, added.size(),
                "sixteen fields, four of them pre-existing, so twelve took a new cell");
        for (int cell = 0; cell < added.size(); cell++) {
            assertEquals(expected.get(cell), midXz(byName.get(added.get(cell))),
                    added.get(cell) + " must be cell " + cell + " of the 20-step grid walked "
                            + "row-major from (-40, -40) that skips the four occupied cells");
        }
    }

    /** {@code (x, z)} of a grid cell, as doubles so a half-block drift cannot hide in a cast. */
    private static List<Double> mid(double x, double z) {
        return List.of(x, z);
    }

    /**
     * {@code field.yml}'s header, implemented: the first {@code count} free cells of a 20-step grid
     * walked in row-major order — {@code z} the outer loop from -40 upward, {@code x} the inner loop
     * from -40 to 40 — skipping the cells already taken.
     */
    private static List<List<Double>> nextFreeGridCells(Collection<List<Double>> taken, int count) {
        Set<List<Double>> occupied = new HashSet<>(taken);
        List<List<Double>> cells = new ArrayList<>(count);
        for (double z = -40.0; cells.size() < count; z += 20.0) {
            for (double x = -40.0; cells.size() < count && x <= 40.0; x += 20.0) {
                if (occupied.add(List.of(x, z))) {
                    cells.add(List.of(x, z));
                }
            }
        }
        return cells;
    }

    @Test
    void aV3MidBindsAllThreeComponents() {
        // The narrow form of the claim above: the shipped file expresses a mid as
        // `mid: {x:, y:, z:}` against a V3, and this fails if any one of the three stops binding.
        FieldConfig config = shippedConfig();
        FieldArea area = config.getFieldsByName().get("strawberry").toArea();

        assertEquals(-20.0, area.mid().getX(), EPSILON);
        assertEquals(64.0, area.mid().getY(), EPSILON);
        assertEquals(0.0, area.mid().getZ(), EPSILON);
    }

    @Test
    void theShippedConfigExpandsIntoAUsableFieldService() {
        // The real wiring: a FieldService built from the real ConfigSupplier.
        FieldService service = new FieldService(TestWorldIds.NAMED, shippedSupplier());

        // A count of four here would survive a field being renamed, reordered or dropped, so the
        // claim is the same sixteen names the config declares, in the order the service holds them.
        assertEquals(MONOLITH_FIELDS, namesOf(service.getFields()),
                "the second hop - FieldDefinition to Field - lost, renamed or reordered a field");

        // The two per-field loops below cannot see two fields sharing a block: each field still
        // holds its own 197 flowers, because Field.addFlower is called whatever the map did. The
        // map is where a collision shows, and a collision is what the 20-step grid exists to
        // prevent - a radius-8 cylinder is 16 across, so 20 leaves four blocks of clearance.
        assertEquals(MONOLITH_FIELDS.size() * RADIUS_8_POSITIONS, service.getFlowerBlocks().size(),
                "sixteen radius-8 discs, so 16 x 197 DISTINCT blocks. Two fields sharing one block "
                        + "would collapse here while both still reported 197 flowers of their own, "
                        + "and the second field's flowers would silently replace the first's");

        for (Field field : service.getFields()) {
            // getArea() is the geometry here. getFlowers() is the monolith's getArea() - see Field's
            // class comment, and do not "fix" this line to iterate flowers.
            assertEquals(RADIUS_8_POSITIONS, field.getArea().positions().size(),
                    field.getName() + " is a radius-8 disc");
            assertEquals(RADIUS_8_POSITIONS, field.getFlowers().size(),
                    field.getName() + " expanded to that many");
            for (FlowerBlock flower : field.getFlowers()) {
                assertTrue(flower.getValue() > 0, field.getName() + " planted an empty flower at "
                        + flower.getPosition());
                assertTrue(flower.getValue() <= FlowerBlock.MAX_VALUE, field.getName() + " planted an "
                        + "over-ceiling flower at " + flower.getPosition());
                assertEquals(field.getName(), flower.getField());
                assertNotNull(flower.getColor(), field.getName() + " planted a colourless flower");
            }
        }
    }

    /**
     * The second hop, for all five constructor arguments and for every field.
     *
     * <p>{@link FieldService}'s config constructor maps a {@code FieldDefinition} to a {@code Field}
     * by hand, once, for the whole catalogue. That mapping is where a copy-paste of the constructor
     * arguments would go wrong — a gate read from the wrong index, an area built from a different
     * bean — and it is invisible from the definition side, which still holds the right number. So
     * the cross-check is against the definition, by name, for every field rather than for the four
     * this used to check.
     */
    @Test
    void everyConstructorArgumentSurvivesTheConfigRoundTripForAllSixteenFields() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        for (Field field : new FieldService(TestWorldIds.NAMED, shippedSupplier()).getFields()) {
            FieldDefinition definition = byName.get(field.getName());
            assertNotNull(definition, field.getName() + " is not a name in the shipped config");

            assertEquals(definition.getBeesRequired(), field.getBeesRequired(),
                    field.getName() + ": PollenManager and getRandomField compare against this");
            assertEquals(definition.getValue(), field.getValue(),
                    field.getName() + ": this is the stage cap the field's flowers are drawn under");
            assertEquals(definition.getFieldColor(), field.getFieldColor(),
                    field.getName() + ": this is what a structure booster filters on, and "
                            + "INFINITIVE selects InfinitiveFlowerBlock");
            assertEquals(definition.getColors(), field.getColors(),
                    field.getName() + ": the weights are copied, so a rewritten map here would "
                            + "silently rebalance the field");

            // Component by component rather than assertEquals on the record: V3 deliberately has no
            // equals - its class comment says adding one would reorder swarm formation and no test
            // here would notice - so FieldArea's generated equals compares mids by identity and can
            // never be true for two cylinders built from the same numbers. Do not "fix" that by
            // giving V3 an equals.
            FieldArea expected = definition.toArea();
            FieldArea actual = field.getArea();

            assertEquals(expected.world(), actual.world(), field.getName() + ": the world's name");
            assertEquals(expected.mid().getX(), actual.mid().getX(), EPSILON, field.getName() + ": mid x");
            assertEquals(expected.mid().getY(), actual.mid().getY(), EPSILON, field.getName() + ": mid y");
            assertEquals(expected.mid().getZ(), actual.mid().getZ(), EPSILON, field.getName() + ": mid z");
            assertEquals(expected.radius(), actual.radius(), EPSILON, field.getName() + ": radius");
            assertEquals(expected.height(), actual.height(), EPSILON, field.getName() + ": height");
        }
    }

    @Test
    void theShippedBeeGatesAreTheMonolithsOnTheBuiltFields() {
        // The gate travels through two hops - YAML to FieldDefinition to Field - and the second
        // hop is where a copy-paste of the constructor arguments would go wrong. The round-trip
        // above covers that hop for every field; this one pins the monolith's ladder at the end of
        // it, where a booster actually reads it.
        Map<String, Integer> gates = new FieldService(TestWorldIds.NAMED, shippedSupplier()).getFields().stream()
                .collect(Collectors.toMap(Field::getName, Field::getBeesRequired));

        assertEquals(MONOLITH_GATES, gates,
                "all sixteen gates, by name - a Map.of of four pairs was what this asserted until the "
                        + "other twelve fields shipped, and it passed with them wrong");
    }

    @Test
    void theShippedFieldNamesAreUnique() {
        // A duplicate would silently drop one of the two fields in getFieldsByName, so the shipped
        // file is checked rather than trusted.
        assertEquals(shippedConfig().getFields().size(), shippedConfig().getFieldsByName().size(),
                "two shipped fields share a name");
    }

    @Test
    void toAreaIsTotalWhenMidWasNeverBound() {
        // What this can actually prove, and all it claims: toArea() does not throw for a bean whose
        // mid was never bound. The `mid` default of `new V3()` is what makes that work, and deleting
        // it breaks exactly this — which is why the assertion is worth having even though nothing
        // in production constructs an unbound FieldDefinition.
        //
        // A null mid is deliberately NOT covered: @NotNull rejects it at bind time, and toArea()'s
        // only caller is the config path, so a null can only arrive from a hand-built bean that has
        // no way to reach FieldService. Asserting it would be pinning unreachable code.
        FieldArea defaults = new FieldDefinition().toArea();

        assertNotNull(defaults);
        assertEquals(0.0, defaults.mid().getX(), EPSILON);
        assertEquals(0.0, defaults.mid().getY(), EPSILON);
        assertEquals(0.0, defaults.mid().getZ(), EPSILON);
        assertEquals(0.0, defaults.radius(), EPSILON);
        assertEquals(0.0, defaults.height(), EPSILON);
    }

    @Test
    void twoFieldsWithTheSameNameAreRejected() {
        FieldConfig config = new FieldConfig();
        config.setFields(List.of(named("same"), named("same"), named("other")));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, config::getFieldsByName);
        assertTrue(thrown.getMessage().contains("'same'"), thrown.getMessage());
    }

    @Test
    void getFieldsByNameIsOrderedAsDeclared() {
        FieldConfig config = new FieldConfig();
        config.setFields(List.of(named("a"), named("b"), named("c")));

        assertEquals(List.of("a", "b", "c"), List.copyOf(config.getFieldsByName().keySet()));
    }

    @Test
    void theBeeGateSurvivesTheConfigRoundTrip() {
        FieldDefinition definition = named("gated");
        definition.setBeesRequired(7);

        Field field = new FieldService(TestWorldIds.NAMED, List.of(new Field(definition.getName(),
                definition.getBeesRequired(), definition.getValue(), definition.getFieldColor(),
                definition.getColors(), definition.toArea())))
                .getField("gated");

        assertNotNull(field);
        assertEquals(7, field.getBeesRequired(), "PollenManager compares against this number");
    }

    private static FieldDefinition named(String name) {
        FieldDefinition definition = new FieldDefinition();
        definition.setName(name);
        definition.setWorld("apiary");
        definition.setFieldColor(FieldColor.WHITE);
        definition.setColors(Map.of(PollenColor.WHITE, 100.0));
        return definition;
    }

}
