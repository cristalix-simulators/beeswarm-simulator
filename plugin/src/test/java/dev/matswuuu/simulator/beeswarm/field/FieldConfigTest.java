package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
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
 * <p>No platform mixins are registered on the mapper. {@code FieldDefinition} holds enums, a
 * {@code V3}, a map and primitives, and none of those need the platform's mixins — if that stops
 * being true this test fails and names the prefix, which is the outcome to want.
 */
class FieldConfigTest {

    private static final double EPSILON = 1e-9;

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

    @Test
    void theShippedConfigBindsTheFields() {
        FieldConfig config = shippedConfig();

        assertEquals(4, config.getFields().size(),
                "field.yml ships 4 of the monolith's 16 fields; the other 12 are deferred with the "
                        + "geometry. See configs/README.md.");
        for (FieldDefinition definition : config.getFields()) {
            assertFalse(definition.getName().isBlank(), "a field with no name");
            assertNotNull(definition.getFieldColor(), definition.getName() + " has no fieldColor");
            assertFalse(definition.getColors().isEmpty(), definition.getName() + " has no colours");
        }
    }

    @Test
    void theShippedGatesAndStageCapsAreTheMonoliths() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        // beesRequired is the gate PollenManager refuses collection below, and value caps the
        // weighted stage pick. Both are gameplay, so neither may drift from the monolith.
        assertEquals(0, byName.get("sunflower").getBeesRequired());
        assertEquals(0, byName.get("dandelion").getBeesRequired());
        assertEquals(5, byName.get("strawberry").getBeesRequired());
        assertEquals(20, byName.get("ant").getBeesRequired(), "the only INFINITIVE field");

        assertEquals(0, byName.get("sunflower").getValue());
        assertEquals(1, byName.get("strawberry").getValue());
        // dandelion's stage cap selects the collapsed starting flower, and ant's sets the
        // starting value of every flower in the only INFINITIVE field. Both were unpinned,
        // so either could drift without a single test noticing.
        assertEquals(0, byName.get("dandelion").getValue());
        assertEquals(1, byName.get("ant").getValue(), "the only INFINITIVE field");
    }

    @Test
    void theShippedFieldColoursAreTheMonoliths() {
        Map<String, FieldDefinition> byName = shippedConfig().getFieldsByName();

        assertEquals(FieldColor.WHITE, byName.get("sunflower").getFieldColor());
        assertEquals(FieldColor.RED, byName.get("strawberry").getFieldColor());
        assertEquals(FieldColor.INFINITIVE, byName.get("ant").getFieldColor(),
                "this is the only value that does anything in Wave 1 - it selects InfinitiveFlowerBlock");

        // Named so the gap is visible if it is ever closed: the monolith had four BLUE fields
        // (blueflower, bamboo, stump, pinetree) and all four were deferred.
        assertTrue(byName.values().stream().noneMatch(d -> d.getFieldColor() == FieldColor.BLUE),
                "no shipped field exercises FieldColor.BLUE - the monolith's four BLUE fields are "
                        + "deferred. If one has been added, delete this assertion rather than let it "
                        + "outlive its reason.");
    }

    @Test
    void theShippedColourWeightsAreTheMonoliths() {
        Map<PollenColor, Double> sunflower = shippedConfig().getFieldsByName().get("sunflower")
                .getColors();

        assertEquals(3, sunflower.size(), "WHITE, RED and BLUE - all three, not two");
        assertEquals(68.0, sunflower.get(PollenColor.WHITE), EPSILON);
        assertEquals(17.0, sunflower.get(PollenColor.RED), EPSILON);
        assertEquals(15.0, sunflower.get(PollenColor.BLUE), EPSILON);

        Map<PollenColor, Double> dandelion = shippedConfig().getFieldsByName().get("dandelion")
                .getColors();

        assertEquals(85.0, dandelion.get(PollenColor.WHITE), EPSILON);
        assertEquals(1.0, dandelion.get(PollenColor.RED), EPSILON);
        assertEquals(5.0, dandelion.get(PollenColor.BLUE), EPSILON);

        // strawberry carries a zero weight, verbatim from the monolith, so the shipped config does
        // exercise the "weight 0 means never draws" path. The monolith had nine zero weights across
        // eight of its sixteen fields. Of the four fields that shipped, strawberry is the only
        // one carrying a zero weight.
        Map<PollenColor, Double> strawberry = shippedConfig().getFieldsByName().get("strawberry")
                .getColors();

        assertEquals(0.0, strawberry.get(PollenColor.BLUE), EPSILON);
        assertEquals(31.0, strawberry.get(PollenColor.WHITE), EPSILON);
        assertEquals(69.0, strawberry.get(PollenColor.RED), EPSILON);

        // ant's weights were unpinned. It is the only INFINITIVE field, so these decide the
        // colour of every flower that never depletes.
        Map<PollenColor, Double> ant = shippedConfig().getFieldsByName().get("ant").getColors();

        assertEquals(3, ant.size());
        assertEquals(2.0, ant.get(PollenColor.WHITE), EPSILON);
        assertEquals(35.0, ant.get(PollenColor.RED), EPSILON);
        assertEquals(45.0, ant.get(PollenColor.BLUE), EPSILON);
    }

    @Test
    void strawberryNeverYieldsABlueFlower() {
        // The behavioural half of the assertion above, and the reason the zero is worth keeping:
        // a weight of 0 must exclude the colour, not divide by a total that happens to be 0.
        FieldService service = new FieldService(List.of(new Field("strawberry", 5, 1, FieldColor.RED,
                shippedConfig().getFieldsByName().get("strawberry").getColors(),
                new FieldArea("apiary", new V3(-20, 64, 0), 8, 0))));

        // 197, not 201: the count of integer (x, z) with x^2 + z^2 <= 64. FieldAreaTest owns the
        // expansion arithmetic; the number here is only here to prove the field actually expanded
        // rather than coming out empty, which is what a mistyped `mid` or `radius` would cause.
        assertEquals(197, service.getField("strawberry").getFlowers().size(),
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
        FieldService service = new FieldService(shippedSupplier());

        assertEquals(4, service.getFields().size());
        for (Field field : service.getFields()) {
            // getArea() is the geometry here. getFlowers() is the monolith's getArea() - see Field's
            // class comment, and do not "fix" this line to iterate flowers.
            assertEquals(197, field.getArea().positions().size(), field.getName() + " is a radius-8 disc");
            assertEquals(197, field.getFlowers().size(), field.getName() + " expanded to that many");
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

    @Test
    void theShippedBeeGatesAreTheMonolithsOnTheBuiltFields() {
        // The gate travels through two hops - YAML to FieldDefinition to Field - and the second
        // hop is where a copy-paste of the constructor arguments would go wrong.
        Map<String, Integer> gates = new FieldService(shippedSupplier()).getFields().stream()
                .collect(Collectors.toMap(Field::getName, Field::getBeesRequired));

        assertEquals(Map.of("sunflower", 0, "dandelion", 0, "strawberry", 5, "ant", 20), gates);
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

        Field field = new FieldService(List.of(new Field(definition.getName(),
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
