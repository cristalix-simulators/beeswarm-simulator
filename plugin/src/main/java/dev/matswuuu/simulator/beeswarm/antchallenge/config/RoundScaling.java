package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

/**
 * A value of the ant challenge that changes with the round, as the speed of the lawnmower does:
 *
 * <pre>
 * value(round) = clamp(base + perRound * (round - 1), min, max)
 * </pre>
 *
 * so round 1 has the {@link #base} value. A {@code null} bound leaves that side open.
 */
@Data
public class RoundScaling {

    private double base;
    private double perRound;
    private Double min;
    private Double max;

    public double get(int round) {
        double value = base + perRound * (Math.max(1, round) - 1);
        if (min != null) value = Math.max(min, value);
        if (max != null) value = Math.min(max, value);
        return value;
    }

    @AssertTrue(message = "min must not be greater than max")
    public boolean isBoundsOrdered() {
        return min == null || max == null || min <= max;
    }

}
