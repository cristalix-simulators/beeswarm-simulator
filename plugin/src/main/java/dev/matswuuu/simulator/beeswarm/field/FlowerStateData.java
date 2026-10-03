package dev.matswuuu.simulator.beeswarm.field;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

/**
 * The base of the state a {@link FlowerBlock} can carry, ported from the monolith's
 * {@code dev.matswuuu.beeswarm.field.flower.data.FlowerStateData}.
 *
 * <p>Only the removal time and the key are ported. The monolith also declared
 * {@code isExpired()} here, and it is present <b>with its clock as a parameter</b> — see
 * {@link #isExpired(long)} for why that is the same method and not a different one.
 */
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class FlowerStateData {

    long removeTime;

    protected FlowerStateData(long removeTime) {
        this.removeTime = removeTime;
    }

    public abstract FlowerStateKey getStateKey();

    /**
     * Whether this state is spent at wall-clock time {@code now}, which is the monolith's
     * {@code isExpired()} with its clock moved to the caller.
     *
     * <p><b>Verbatim, including the comparison.</b> The monolith was
     * {@code System.currentTimeMillis() >= removeTime}, so a state is spent <em>at</em> its deadline
     * rather than after it — a producer that wrote {@code now + 2000} is removed on the sweep at
     * {@code now + 2000}, not one tick later. {@code <} would push that out by a whole sweep period
     * and is the kind of one-character change nothing notices.
     *
     * <p>It took no argument in the monolith because {@code FlowerStateUpdateScheduled} was a Spring
     * component that read the wall clock for the whole sweep, so one {@code isExpired()} per state
     * cost one syscall and gave every state in the pass the same answer. Here the clock is a
     * parameter for the reason {@link dev.matswuuu.simulator.beeswarm.field.FieldService#regrow(long)}
     * takes one: a sweep that reads a wall clock cannot be tested without pinning a global, and the
     * frozen {@code commons} {@code TimeUtil.currentTimeMillis} is exactly such a global.
     *
     * @param now a {@link dev.matswuuu.simulator.beeswarm.util.TimeUtil#millis()}-style stamp
     */
    public boolean isExpired(long now) {
        return now >= this.removeTime;
    }

}
