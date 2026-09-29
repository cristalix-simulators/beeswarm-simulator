package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code configs/field.yml}, bound by the real {@code ConfigurationService} and then
 * handed to a real {@link FieldService}.
 *
 * <p>{@code ConfigResourcesTest} proves the prefix binds. That is not the same as proving the game
 * can use it: this one also expands it. It is what catches a duplicate field name, a colour the
 * {@link PollenColor} enum does not have, a {@code mid} the YAML could not express, or a radius
 * large enough to build a field nobody asked for.
 *
 * <p>No platform mixins are registered on the mapper. {@code FieldDefinition} holds enums, a
 * {@code V3}, a map and primitives, and none of those need the platform's mixins — if that stops
 * being true this test fails and names the prefix, which is the outcome to want.
 */
class FieldConfigTest {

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

        assertTrue(config.getFields().size() >= 2,
                "field.yml is @NotEmpty, so this cannot be an empty list: " + config.getFields());
        for (FieldDefinition definition : config.getFields()) {
            assertNotNull(definition.getName(), "a field with no name");
            assertNotNull(definition.getFieldColor(), definition.getName() + " has no fieldColor");
            assertTrue(definition.getColors().size() > 0, definition.getName() + " has no colours");
            assertNotNull(definition.toArea().mid(), definition.getName() + " has no mid");
        }
    }

    @Test
    void theShippedConfigExpandsIntoAUsableFieldService() {
        // The real wiring: a FieldService built from the real ConfigSupplier.
        FieldService service = new FieldService(shippedSupplier());

        assertTrue(service.getFields().size() >= 2);
        for (Field field : service.getFields()) {
            assertTrue(field.getArea().positions().size() > 0,
                    field.getName() + " expanded to no blocks at all");
            assertTrue(field.getBeesRequired() >= 0, field.getName() + " has a negative bee gate");
        }
    }

    @Test
    void theShippedFieldNamesAreUnique() {
        // A duplicate would silently drop one of the two fields in getFieldsByName, so the shipped
        // file is checked rather than trusted.
        assertEquals(shippedConfig().getFields().size(), shippedConfig().getFieldsByName().size(),
                "two shipped fields share a name");
    }

    @Test
    void aDefinitionThatNeverBoundStillHasAUsableMid() {
        FieldDefinition definition = new FieldDefinition();

        FieldArea area = definition.toArea();

        assertNotNull(area, "toArea() must not NPE on a config that parsed but omitted the mid");
        assertEquals(0.0, area.mid().getX(), 1e-9);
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
