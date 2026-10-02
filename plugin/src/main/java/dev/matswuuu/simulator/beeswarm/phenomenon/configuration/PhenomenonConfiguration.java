package dev.matswuuu.simulator.beeswarm.phenomenon.configuration;

import dev.matswuuu.simulator.beeswarm.field.ProbabilityMap;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Duration;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.phenomenon} config: which phenomena exist, how likely each one is,
 * and how long the server waits between them. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.configuration.PhenomenonConfiguration}, whole.
 *
 * <p>Two keys, and they are the whole of {@code phenomenon.yml} in the monolith — that file held
 * exactly a {@code probability} map and a {@code period}, and nothing else. The per-phenomenon
 * declarations live in three sibling prefixes at
 * {@code simulator.beeswarm.phenomenon.{draught,rain,snow}}.
 *
 * <h2>The weights are RELATIVE and the picker normalises them</h2>
 *
 * <p>The shipped map is {@code rain: 0.5, draught: 0.5, goo-slime: 0.3, snow: 0.25} and their sum is
 * {@code 1.55}, not {@code 1}. {@link ProbabilityMap} lays the entries out on a cumulative axis
 * keyed by the running total and draws {@code uniform[0, sum)}, so the number a reader has to read
 * is the <em>ratio</em> of a weight to the total: rain is drawn 32% of the time, draught 32%,
 * goo-slime 19% and snow 16%. A weight is not a percentage here and never was, even though the field
 * is called {@code probability}.
 *
 * <p>A weight of zero or less means "never", and that is {@link ProbabilityMap}'s own rule rather
 * than one added here: it skips non-positive entries outright, so {@code rain: 0} is a supported way
 * to switch a phenomenon off without deleting its entry. It is also why {@code @PositiveOrZero} and
 * not {@code @Positive}.
 *
 * <h2>ProbabilityMap is borrowed from {@code field/}, and that is what its own javadoc asks for</h2>
 *
 * <p>{@link ProbabilityMap} lives in {@code dev.matswuuu.simulator.beeswarm.field} and its class
 * comment names this exact case: "the monolith's copy sat in {@code beeswarm-constants} and had
 * eight callers outside the field: jelly beans, the amulet, the sprout configuration, bee abilities,
 * <b>phenomena</b>, the item modifier reward handler and the sprout summoner. […] the first one to
 * need this from outside this package should move it to {@code commons} […] <b>Do not add a second
 * copy.</b>" This is that first caller. The class is <em>used</em> from outside {@code field/} here
 * and not moved, because moving it is a change to a frozen package's public surface that this slice
 * has no reason to make; the decision it asks for is a later one and it is recorded rather than
 * taken quietly.
 *
 * <h2>What is not here</h2>
 *
 * <p>Nothing. This file held two keys in the monolith and holds two here, and neither is re-keyed
 * beyond the kebab-to-camel rename that {@code conflictingPhenomenons} needed in the three
 * per-phenomenon files. The only spelling change is {@code period: 15m} → {@code PT15M}, for the
 * reason {@link Phenomenon#getDuration()} gives.
 */
@Data
public class PhenomenonConfiguration {

    /**
     * How likely each phenomenon is to be drawn, by id. {@code @NotEmpty} because an empty picker is
     * not a degenerate configuration — it is a server where no phenomenon ever happens — and
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} would have no way to say
     * so at boot rather than once every five seconds in a log.
     */
    @NotEmpty
    private Map<@NotBlank String, @PositiveOrZero Double> probability = Map.of();

    /**
     * How long the server waits after a phenomenon finishes before drawing the next one.
     * {@code PT15M} in the shipped file.
     *
     * <p>Measured from the moment the phenomenon was <em>drawn</em>, not from the moment it ended —
     * the service writes {@code next = now + period} immediately before it starts one. So the gap
     * between one phenomenon ending and the next beginning is {@code period} <em>minus</em> that
     * phenomenon's duration: five or ten minutes off fifteen. That is the monolith's
     * {@code next = current + period} and it is not corrected here, because "every fifteen minutes,
     * whether or not the last one is over" is a legible rule and the alternative is a silent change
     * to how often weather happens.
     *
     * <p>{@code @NotNull} and no lower bound, for {@link Phenomenon#getDuration()}'s reason: a zero
     * period would draw a phenomenon on the very next sweep, which is a busy loop rather than a
     * crash, and nothing else in the codebase validates a {@link Duration}.
     */
    @NotNull
    private Duration period = Duration.ofMinutes(15L);

    /**
     * The picker, built fresh on every call, verbatim from the monolith's {@code getProbabilityMap()}.
     *
     * <p>A method rather than a field on purpose, and the reason is the same one that makes every
     * other config in this project a supplier rather than a captured bean:
     * {@code ConfigurationService.reload()} rebinds a prefix into a <em>fresh instance</em>, so a
     * {@code ProbabilityMap} built once would freeze the weights at boot and a {@code /sim reload}
     * that rebalanced them would not take effect until the next restart.
     */
    public ProbabilityMap<String> getProbabilityMap() {
        return new ProbabilityMap<>(this.probability);
    }
}