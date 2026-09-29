package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.config.StatConfig;
import dev.matswuuu.simulator.stat.config.StatDefinition;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Fails startup when a stat name Beeswarm depends on is absent from the platform's
 * {@code simulator.stat}.
 *
 * <p>{@code SimulatorPlayer.getStatValue} already throws on an unregistered name, so this is not
 * about turning a silent failure into a loud one. It is about <em>when</em>: without this check
 * a missing name surfaces as an exception on whichever player's action first reads that stat, one
 * name at a time, in production. {@link #validate} names the entire gap, once, at boot.
 */
public final class StatRegistry {

    private StatRegistry() {
    }

    /** The required names {@code config} does not declare, sorted. */
    public static List<String> validate(StatConfig config) {
        // An unbound StatConfig leaves its @NotEmpty Set null; that means "nothing is declared",
        // which is the same answer as an empty set rather than an NPE.
        Set<StatDefinition> definitions = config == null ? null : config.getStats();
        Set<String> declared = definitions == null
                ? Set.of()
                : definitions.stream()
                        .map(StatDefinition::getName)
                        .collect(Collectors.toUnmodifiableSet());

        return BeeStatNames.allRequired().stream()
                .filter(name -> !declared.contains(name))
                .sorted()
                .toList();
    }

    public static void register(StatConfig config) {
        List<String> missing = validate(config);
        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "simulator.stat is missing definitions required by Beeswarm: " + missing);
        }
    }

}
