package dev.matswuuu.simulator.beeswarm.flower.state;

import dev.matswuuu.simulator.beeswarm.flower.Flower;
import lombok.Getter;

/**
 * A timed state of a flower, applied with
 * {@link dev.matswuuu.simulator.beeswarm.flower.FlowerService#applyState(Flower, FlowerState)}.
 *
 * <p>A flower has at most one state of each type. A state instance is applied once: it is bound to
 * its flower when applied and removed for good once its {@link #getRemoveTime() remove time} passes
 * or a state of the same type replaces it.
 */
@Getter
public abstract class FlowerState {

    /**
     * The epoch millis at which the state is removed from its flower.
     */
    private final long removeTime;
    private Flower flower;

    protected FlowerState(long removeTime) {
        this.removeTime = removeTime;
    }

    /**
     * Binds the state to the flower it is applied to. Called by the flower service only.
     *
     * @throws IllegalStateException if the state is already applied to a flower
     */
    public void bind(Flower flower) {
        if (this.flower != null) {
            throw new IllegalStateException("Flower state is already applied. type=" + getClass().getSimpleName());
        }
        this.flower = flower;
    }

}
