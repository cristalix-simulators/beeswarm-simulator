package dev.matswuuu.simulator.beeswarm.field.sprout.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.sprout} config: how likely each sprout kind is, how long one lives,
 * how long the server waits between random ones, and the seven kinds' own tables. The monolith's
 * {@code dev.matswuuu.beeswarm.field.sprout.SproutConfiguration}, with its {@code @Bean
 * sproutsJson} half moved to {@link SproutTables}.
 *
 * <h2>ONE prefix, and the monolith needed two files for it</h2>
 *
 * <p>The monolith declared this bean at {@code @ConfigurationProperties("sprout")} and the seven
 * tables under the key path {@code sprout.type.<name>} — {@code sprout/sprout.yml} for the former
 * and one file per kind for the latter. All eight sat on the same merged key path, so one prefix
 * here holds all eight: {@code configs/sprout.yml} declares {@code simulator.beeswarm.sprout} and
 * nothing else, and {@link #getTypes()} is the {@code type} array the monolith read out of raw
 * JSON.
 *
 * <p>Renaming {@code type} to {@code types} is the kebab-to-camel convention every other game
 * config in {@code configs/} follows, and it is needed here for a second reason: {@code type} is
 * the discriminator key on {@code dev.matswuuu.simulator.reward.config.Reward}, and this map's
 * values are not rewards — a config whose key means one thing in this file and another three
 * packages away is the ambiguity this wave removed everywhere else.
 *
 * <h2>The weights are RELATIVE, and this is the monolith's own shape</h2>
 *
 * <p>The shipped map sums to {@code 96.17}, not {@code 1}:
 * {@code commonsprout 60, raresprout 28, epicsprout 3, legendarysprout 0.15, emeraldsprout 0.02,
 * gummysprout 5}. So a reader has to divide: a common sprout is drawn 62% of the time, a rare 29%,
 * an epic 3.1%, a legendary 0.16% and an emerald one 0.02%. A weight of zero or less means never,
 * which is why {@link #getSproutChances()} is {@code @PositiveOrZero} and not {@code @Positive} —
 * the reason {@code configs/event.yml} states for its own durations.
 *
 * <h2>{@code moonsprout} is not in the map, and that is the point of it</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutName#MOON_SPROUT} has a table and no
 * weight: {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} substitutes it for a
 * drawn common sprout at night. So there are seven tables and six weights.
 *
 * <h2>{@link #getFadeTime()} is how long a sprout survives unfilled</h2>
 *
 * <p>The monolith wrote it into every sprout as {@code removeTime = now + fadeTime} at spawn, and
 * the sweep drops a sprout whose {@code removeTime} has passed. {@code PT8M} in the shipped file,
 * re-keyed from Spring's {@code "pt8m"} because Jackson reads {@link Duration} as ISO-8601 — the
 * same spelling change {@code configs/event.yml} records for its own durations.
 */
@Data
public class SproutConfig {

    /**
     * How likely each sprout kind is to be drawn, by kind name. See the class comment for the
     * relative scale and for the missing moon entry.
     *
     * <p>{@code @NotEmpty} because an empty picker is not a degenerate configuration, it is a
     * server where a sprout never appears on its own — and
     * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} draws through
     * {@link dev.matswuuu.simulator.util.WeightedRandomPicker}, whose constructor throws on an
     * empty map with no name in the message. A boot failure naming the prefix is the difference
     * between a config defect and a mystery.
     */
    @NotEmpty
    private Map<@NotBlank String, @PositiveOrZero Double> sproutChances = new LinkedHashMap<>();

    /**
     * How long an unpopulated sprout lives, as an offset from its spawn.
     *
     * <p>{@code PT8M}. Not a lower bound: a zero here would make every sprout vanish on the sweep
     * after the one it spawned on, which is a legitimate way to switch the feature off without
     * deleting it.
     */
    @NotNull
    private Duration fadeTime = Duration.ofMinutes(8L);

    /**
     * How long the server waits after drawing before it may draw again.
     *
     * <p>{@code PT15M}, and measured from the moment the sprout was <em>drawn</em> rather than when
     * it disappears — the sweep writes {@code nextSpawned = now + randomSpawnTime} before it looks
     * for a field. So the quiet time between one sprout appearing and the next is the period minus
     * this sprout's {@code fadeTime}: eight minutes off fifteen. That is the monolith's
     * {@code nextSpawned = current + randomSpawnTime} and it is not corrected, because "every
     * fifteen minutes whether or not the last one is still there" is a legible rule.
     */
    @NotNull
    private Duration randomSpawnTime = Duration.ofMinutes(15L);

    /**
     * The seven kinds, keyed by the sprout name.
     *
     * <p>{@code @NotEmpty} for the same reason {@link #getSproutChances()} is: no tables is a server
     * where the sprout summoner NPC summons nothing and the sweep's random draw has nothing to
     * spawn.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull @Valid SproutDefinition> types = new LinkedHashMap<>();

}
