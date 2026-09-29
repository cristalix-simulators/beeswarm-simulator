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
 * {@code isExpired()} here, and it is deliberately absent: it reads
 * {@code System.currentTimeMillis()}, so every caller would get a different answer and a test could
 * not pin one. The effect that expires a state owns its own deadline, and the sweep that removes
 * it is a later wave.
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

}
