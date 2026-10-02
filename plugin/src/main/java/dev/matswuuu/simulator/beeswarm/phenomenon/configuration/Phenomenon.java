package dev.matswuuu.simulator.beeswarm.phenomenon.configuration;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

/**
 * What every phenomenon declares: how long it lasts, and which other phenomena it cannot run beside.
 * The monolith's {@code dev.matswuuu.beeswarm.phenomenon.configuration.Phenomenon}, verbatim.
 *
 * <p>Two keys, and both are read by {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}
 * rather than by any handler:
 * {@code duration} by
 * {@link dev.matswuuu.simulator.beeswarm.phenomenon.BasePhenomenonHandler#start()}, and
 * {@code conflictingPhenomenons} by
 * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService#start(String)} — which reads
 * it <em>before</em> calling the handler's own {@code start()}, so a conflicting phenomenon is always
 * stopped first and never two run at once.
 *
 * <h2>The conflict graph is asymmetric in the shipped files, and the asymmetry is load-bearing</h2>
 *
 * <p>{@code draught} lists {@code [rain, snow]}, {@code rain} lists {@code [draught]} and
 * {@code snow} lists {@code [draught, rain]}. Only <em>one</em> of those lists is consulted per start
 * and it is the starting phenomenon's own — there is no fixpoint and no validation that the relation
 * is symmetric. So starting {@code rain} stops a running {@code draught}, and starting
 * {@code draught} stops a running {@code rain}, while starting {@code snow} stops both. The two
 * omissions are harmless in practice because {@code rain} and {@code snow} also both set the storm
 * flag and would otherwise fight over it — but that is luck, not design, and nothing here papers over
 * it: the lists are carried exactly as the monolith wrote them.
 *
 * <h2>An unlisted conflict id is a warning, not a failure</h2>
 *
 * <p>{@code conflictingPhenomenons} names phenomena by the same strings
 * {@code simulator.beeswarm.phenomenon.probability} uses, and
 * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} hands each of them to a
 * conflict stop. So there are two ways to be wrong here and the monolith only had one of them:
 *
 * <ul>
 *   <li><b>A name that is configured and has a handler.</b> Stopped, exactly as intended.</li>
 *   <li><b>A name that is configured but has NO handler in this build</b> — which is {@code snow},
 *       in {@code draught}'s own list. It cannot be running, because the picker will not draw it, so
 *       there is nothing to stop and the start proceeds. This case does not exist in the monolith,
 *       where every configured phenomenon had a handler; a literal port of its conflict loop made
 *       <em>starting a draught throw</em>, and
 *       {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler} swallowed it. See
 *       {@code PhenomenonService.stopConflict}.</li>
 *   <li><b>A name in no {@code probability} entry at all</b> — a typo. Warned, once per start,
 *       naming the phenomenon that asked for it.</li>
 * </ul>
 */
@Data
public abstract class Phenomenon {

    /**
     * How long the phenomenon runs, from the instant {@code start()} commits its deadline.
     *
     * <p>{@code PT10M} for draught and rain and {@code PT5M} for snow in the shipped file — ISO-8601,
     * because this platform binds {@link Duration} through Jackson and the monolith's {@code 10m} is
     * Spring's relaxed shorthand. The same re-keying {@link dev.matswuuu.simulator.beeswarm.flame.FlameConfiguration#getLifetime()}
     * records.
     *
     * <p>{@code @NotNull} and no lower bound. Jakarta Bean Validation's duration constraints
     * ({@code @DurationMin}) are used nowhere in this project and adding one family here would be a
     * new dependency on a validator behaviour nothing else is tested against. A zero duration is
     * reachable and is not a crash — see
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.BasePhenomenonHandler#start()}.
     */
    @NotNull
    private Duration duration = Duration.ofMinutes(10L);

    /**
     * The ids this phenomenon cannot run beside. Empty means "nothing", which is a legal answer and
     * is why this is {@code @NotNull} rather than {@code @NotEmpty}: an empty conflict set is a
     * design choice, and a bean constraint that cannot express it would push the choice into a
     * subclass that has no reason to exist.
     */
    @NotNull
    private Set<@NotNull String> conflictingPhenomenons = Collections.emptySet();
}