package dev.matswuuu.simulator.beeswarm.phenomenon;

/**
 * One running phenomenon: which one, when it began, and the instant it ends by.
 *
 * <p>The monolith's {@code dev.matswuuu.beeswarm.phenomenon.PhenomenonData}, verbatim — a record of
 * three values and no behaviour, because the only thing it was ever for was to be replayed to a
 * player who loaded the mod mid-event.
 *
 * <h2>The replay it was for did not come with it</h2>
 *
 * <p>{@code BeeSwarmModLoadedPhenomenonEventListener} iterated
 * {@code PhenomenonService.getActivePhenomenons().values()} and sent each one down
 * {@code bss:phn-start}, and that payload's only reader is
 * {@code beeswarm-mod-ui}'s {@code PhenomenonStartPayloadListener} — an FXML HUD bar element. This
 * repository's {@code mod} is a twelve-line entrypoint, {@code simulator-mod-ui} has no client, and
 * {@code BssChannel.PHENOMENON_START} is frozen and already declared, so nothing here sends it.
 * See {@link PhenomenonService} for the whole argument and the report for what would have to exist
 * first.
 *
 * <h2>The two instants are NOT the same instant, and the difference is the phenomenon's life</h2>
 *
 * <p>{@code startTime} is stamped by {@link PhenomenonService#start} <em>after</em> the handler's own
 * {@code start()} has run, and {@code finishTime} is read out of the handler immediately afterwards.
 * That is the monolith's order, and it means {@code finishTime >= startTime} always: the window is
 * measured from the moment the handler committed it, not from the moment the service decided.
 *
 * <p>A record is the right shape and not a Lombok {@code @Data} class, because this value is never
 * mutated — {@link PhenomenonService} replaces the whole entry when a phenomenon restarts, which is
 * what the monolith's {@code activePhenomenons.put} did.
 *
 * @param id         the phenomenon's config id — {@link dev.matswuuu.simulator.beeswarm.phenomenon
 *                   .natural.DraughtPhenomenonHandler#ID} and friends, which are also the keys in
 *                   {@code simulator.beeswarm.phenomenon.probability} and in the
 *                   {@code conflictingPhenomenons} sets
 * @param startTime  wall-clock millis when it began, read from the service's injected clock
 * @param finishTime wall-clock millis after which {@link PhenomenonHandler#isActive(long)} answers
 *                   false, which is the handler's own deadline rather than a second reading of the
 *                   clock
 */
public record PhenomenonData(String id,
                             long startTime,
                             long finishTime) {
}