package dev.matswuuu.simulator.beeswarm.phenomenon;

import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon;

/**
 * One phenomenon's behaviour: what it is called, how long it lasts, and what it does to the world
 * while it is on. The monolith's {@code dev.matswuuu.beeswarm.phenomenon.PhenomenonHandler},
 * verbatim in shape.
 *
 * <p>Four phenomena implement this, and exactly two of them have a ported effect — see
 * {@link PhenomenonService}'s class comment for which and why. The interface exists for all four
 * because the <em>registry</em> is what a phenomenon is: a named, timed, conflicting server-wide
 * state change with an announcement, and the effects are what a particular one happens to carry.
 *
 * <h2>{@code isActive} takes the instant, and that is a real departure</h2>
 *
 * <p>The monolith's default was
 *
 * <pre>{@code
 *   default boolean isActive() { return getFinishTime() > System.currentTimeMillis(); }
 * }</pre>
 *
 * <p>and it could be nothing else, because a Java interface default method has nowhere to be handed
 * a clock. Here the instant is a parameter, for the reason
 * {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectContainer#isEnded(long)} is written that
 * way: every reader of {@link #getFinishTime()} would otherwise get a slightly different answer, a
 * test could not pin one, and "does the service think this is running" would be a second opinion
 * rather than the same opinion the sweep acts on.
 *
 * <p>The semantics are otherwise unchanged: strictly greater than, so a phenomenon is inactive on
 * the very millisecond its deadline passes — which is also the test the expiry sweep applies, since
 * the monolith's was {@code if (current >= finishTime) stop(id, true)}.
 */
public interface PhenomenonHandler {

    /**
     * The config id, which is also the key in {@code simulator.beeswarm.phenomenon.probability}, in
     * every {@code conflictingPhenomenons} set, and in
     * {@link PhenomenonService#activePhenomenons()}.
     *
     * <p>Never blank: {@link PhenomenonService}'s constructor indexes every handler under this value
     * and refuses a duplicate, so two handlers claiming one id is a boot failure naming the id rather
     * than one silently shadowing the other.
     */
    String getId();

    /**
     * The phenomenon's declaration, verbatim from config — its duration and the phenomena it
     * conflicts with. Read for {@code duration} by
     * {@link BasePhenomenonHandler#start()} and for {@code conflictingPhenomenons} by
     * {@link PhenomenonService#start(String)}.
     */
    Phenomenon getPhenomenon();

    /**
     * The instant this phenomenon ends, or {@code 0} when it has never started.
     *
     * <p><b>{@code 0} means "not running", not "running with no deadline".</b> That is the monolith's
     * convention and {@link PhenomenonService#update()} reads it as such: {@code if (finishTime == 0)
     * continue;} skips the phenomenon entirely rather than expiring it. It also means
     * {@link #start()} and {@link #stop()} must both leave the field in one of exactly two states.
     */
    long getFinishTime();

    /**
     * Whether this phenomenon is still running at {@code now}.
     *
     * @param now wall-clock millis. See the class comment on why this is a parameter.
     */
    default boolean isActive(long now) {
        return getFinishTime() > now;
    }

    /**
     * Turns the phenomenon on and commits its deadline.
     *
     * <p><b>Idempotence is not required and is not provided.</b> The monolith's
     * {@code BasePhenomenonHandler.start} recomputed {@code finishTime = now + duration} every call,
     * so a second start on a live phenomenon <em>extended</em> it rather than restarting it. That is
     * preserved. {@link PhenomenonService} never calls it twice without a stop in between — the
     * expiry sweep owns the stop — so the difference is only reachable by a caller that reaches past
     * the service, and there is none.
     *
     * <p>Subclasses call {@code super.start()} FIRST and then apply their own effects, which is the
     * monolith's order and the reason an effect can rely on {@link #getFinishTime()} already being
     * committed.
     */
    void start();

    /**
     * Turns the phenomenon off and undoes everything {@link #start()} did.
     *
     * <p><b>Subclasses call {@code super.stop()} first</b>, for the same ordering reason.
     *
     * <p>The monolith's implementations are not exception-safe in any interesting way and neither
     * are these: each is a short sequence of field writes, and one that threw halfway would leave the
     * deadline cleared and its effects half-undone. {@code SafeScheduler} would catch it and the
     * <em>next</em> {@code update()} would carry on — which is the reason the service's expiry sweep
     * is guarded rather than raw.
     */
    void stop();
}