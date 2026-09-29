package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.config.FlatStatDefinition;
import dev.matswuuu.simulator.stat.config.StatConfig;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatRegistryTest {

    private static StatConfig configWith(String... names) {
        StatConfig config = new StatConfig();
        config.setStats(Arrays.stream(names)
                .map(name -> {
                    FlatStatDefinition definition = new FlatStatDefinition();
                    definition.setName(name);
                    definition.setDefaultValue(1.0);
                    return definition;
                })
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new)));
        return config;
    }

    @Test
    void everyComposedColorNameMustBeDeclared() {
        StatConfig config = configWith(BeeStatNames.allRequired().toArray(String[]::new));
        assertTrue(StatRegistry.validate(config).isEmpty(),
                "unexpected missing names: " + StatRegistry.validate(config));
    }

    /**
     * The whole gap, sorted, not a sample of it. {@code SimulatorPlayer.getStatValue} throws on
     * an unregistered name, but one name at a time and only once a player touches that stat;
     * this reports every missing name at once, at startup.
     */
    @Test
    void missingNamesAreReportedSortedAndComplete() {
        List<String> missing = StatRegistry.validate(configWith(BeeStatNames.POLLEN));

        assertFalse(missing.contains(BeeStatNames.POLLEN), "the one declared name must not be reported");
        assertTrue(missing.contains(BeeStatNames.HONEY_PER_POLLEN), missing.toString());
        assertTrue(missing.contains(BeeStatNames.CONVERT_RATE), missing.toString());
        assertTrue(missing.contains(BeeStatNames.instantConversion(PollenColor.BUBBLE)), missing.toString());
        assertEquals(BeeStatNames.allRequired().size() - 1, missing.size());
        assertEquals(missing.stream().sorted().toList(), missing);
    }

    @Test
    void registerThrowsWhenNamesAreMissing() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> StatRegistry.register(configWith(BeeStatNames.POLLEN)));
        assertTrue(thrown.getMessage().contains(BeeStatNames.CONVERT_RATE),
                "the message must name what is missing: " + thrown.getMessage());
    }

    @Test
    void registerAcceptsCompleteConfig() {
        assertDoesNotThrow(() ->
                StatRegistry.register(configWith(BeeStatNames.allRequired().toArray(String[]::new))));
    }

}
