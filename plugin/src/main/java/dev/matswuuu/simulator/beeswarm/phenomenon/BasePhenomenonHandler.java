package dev.matswuuu.simulator.beeswarm.phenomenon;

import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon;

import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * The deadline half of a phenomenon handler: {@link #start()} commits a finish time,
 * {@link #stop()} clears it, and a subclass adds its effects around both. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.BasePhenomenonHandler}.
 *
 * <h2>The clock is injected, and that is the only difference from the monolith</h2>
 *
 * <p>The monolith's was
 *
 * <pre>{@code
 *   @Override public void start() {
 *       this.finishTime = System.currentTimeMillis() + phenomenon.getDuration().toMillis();
 *   }
 *   @Override public void stop() { this.finishTime = 0; }
 * }</pre>
 *
 * <p>verbatim, and a phenomenon whose whole life is five minutes could be proved only by waiting five
 * minutes. Here the instant comes from the {@link LongSupplier} this class is built with —
 * production passes {@link System#currentTimeMillis}, a test passes a mutable one — for the reason
 * {@link dev.matswuuu.simulator.beeswarm.flame.FlameService} takes one and
 * {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectContainer} takes its instant as a
 * parameter. It is stated plainly because it is a real departure from the monolith's shape.
 *
 * <p><b>Every handler and the service get the same instance in production</b>, because they must
 * agree: the service compares a deadline this class wrote against its own clock, and two clocks
 * that disagree by even a millisecond would expire a phenomenon a millisecond early or late. The
 * composition root passes one method reference to both, and
 * {@code PhenomenonServiceTest} passes one to the service and to each handler it builds.
 *
 * @param <T> the concrete declaration, so a subclass reads its own fields without a cast
 */
public abstract class BasePhenomenonHandler<T extends Phenomenon> implements PhenomenonHandler {

    /**
     * The phenomenon's declaration. {@code protected} for the same reason it was in the monolith:
     * Lombok's {@code @FieldDefaults(level = AccessLevel.PROTECTED)} made the field protected, and a
     * subclass that only needs {@link PhenomenonHandler#getPhenomenon()} still has it.
     */
    protected final T phenomenon;

    /** The wall clock. See the class comment. Never null. */
    private final LongSupplier clock;

    /**
     * The monolith's field, verbatim, including its {@code 0} sentinel. {@code private} rather than
     * the monolith's package-private {@code long finishTime} because {@link #getFinishTime()} is the
     * only way anything outside this class is allowed to read it, and a subclass that wrote it
     * directly could commit a deadline nobody accounts for.
     */
    private long finishTime;

    protected BasePhenomenonHandler(T phenomenon, LongSupplier clock) {
        this.phenomenon = Objects.requireNonNull(phenomenon, "phenomenon");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * The declaration under its concrete type.
     *
     * <p>{@link #getPhenomenon()} has to return {@link Phenomenon} because that is what
     * {@link PhenomenonHandler} declares, and a subclass reading {@code phenomenon.getDuration()}
     * through it would need a cast at every use. This is the typed view of the same object, not a
     * second one.
     */
    protected T declaration() {
        return this.phenomenon;
    }

    /** The wall clock, for a subclass whose effects are timed — see {@link #clock}. */
    protected LongSupplier clock() {
        return this.clock;
    }

    @Override
    public Phenomenon getPhenomenon() {
        return this.phenomenon;
    }

    @Override
    public long getFinishTime() {
        return this.finishTime;
    }

    /**
     * Commits the deadline: {@code now + duration}, verbatim.
     *
     * <p>A zero or negative duration is not rejected, and the consequence is worth naming rather than
     * defending against. The deadline would be {@code <= now}, {@link #isActive(long)} would answer
     * false immediately, and the very next {@link PhenomenonService#update()} would stop it — so a
     * phenomenon with no duration is one that starts and ends inside five seconds and says so twice.
     * That is the monolith's behaviour for the same input, and it is not a crash. The declared
     * durations are five and ten minutes.
     */
    @Override
    public void start() {
        this.finishTime = this.clock.getAsLong() + this.phenomenon.getDuration().toMillis();
    }

    @Override
    public void stop() {
        this.finishTime = 0L;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + getId() + ", finishTime=" + this.finishTime + ']';
    }
}