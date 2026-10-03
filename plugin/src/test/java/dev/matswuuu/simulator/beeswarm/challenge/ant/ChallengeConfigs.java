package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeReward;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Ad-hoc {@link AntChallengeConfig}s, for the two branches the shipped table cannot reach.
 *
 * <p>{@link #shifted()} puts the lowest band at 100, so a score of zero has nothing to take — the
 * monolith's {@code floorEntry(score + 1).getValue()} would have thrown a {@link
 * NullPointerException} there, and that throw would have come out of a Bukkit repeating task.
 * {@link #only(List)} replaces the table outright, so a test can ask about an empty one or about a row
 * whose probability is certain.
 *
 * <p><b>A fixed bean rather than a bound one, and the reason is worth stating.</b> The alternative
 * would be to write the modified config back through the real {@link
 * dev.matswuuu.config.ConfigurationService}, and that re-reads the <em>classpath</em> file — the
 * modification is discarded and the test would be asserting against the shipped table while believing
 * it had moved. {@link #fixed} is the platform's own interface implemented over a value, which is the
 * same thing a {@code /sim reload} produces: one instance the service reads per call.
 */
final class ChallengeConfigs {

    private ChallengeConfigs() {
    }

    /**
     * The shipped table with every key shifted up by 100, so the bottom band is 100 and a score below
     * that finds nothing.
     */
    static ConfigSupplier<AntChallengeConfig> shifted() {
        AntChallengeConfig config = AntChallengeFixtures.shippedConfig().get();
        NavigableMap<Integer, List<AntChallengeReward>> shifted = new TreeMap<>();
        config.getRewards().forEach((key, rows) -> shifted.put(key + 100, rows));
        config.setRewards(shifted);
        return fixed(config);
    }

    /** A config whose only band is {@code 0} and holds exactly {@code rows}. */
    static ConfigSupplier<AntChallengeConfig> only(List<AntChallengeReward> rows) {
        AntChallengeConfig config = new AntChallengeConfig();
        config.setRewards(new TreeMap<>(Map.of(0, rows)));
        // The bean is @NotEmpty on waves, so a hand-built config with none is not one a real bind could
        // produce. The shipped ladder is carried so the question stays about the reward table.
        config.setWaves(new TreeMap<>(Map.of(1, Map.of("regular-ant", 1))));
        return fixed(config);
    }

    /** One instance, read per call: the platform's interface over a value. */
    private static ConfigSupplier<AntChallengeConfig> fixed(AntChallengeConfig config) {
        return new ConfigSupplier<>() {

            @Override
            public AntChallengeConfig get() {
                return config;
            }

            @Override
            public void onReload(Consumer<AntChallengeConfig> before, Consumer<AntChallengeConfig> after) {
                // Nothing to do: a fixed bean has no other instance to swap in, and the two consumers
                // the platform hands a reload hook are the ones that would be told about it. Declared so
                // this is a real supplier rather than a lambda, because the interface has two abstract
                // methods and so is not functional.
            }

        };
    }

}