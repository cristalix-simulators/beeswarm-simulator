package dev.matswuuu.simulator.beeswarm.phenomenon.configuration;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The draught's declaration: it lasts ten minutes, it cannot run beside rain or snow, and while it
 * is on a flame lives twice as long. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.configuration.DraughtPhenomenon}, minus its
 * {@code effect} field — see the exclusions below.
 *
 * <p>{@code @EqualsAndHashCode(callSuper = true)} because the two keys that matter — the duration and
 * the conflict set — live on {@link Phenomenon}, and without this a draught and a rain with identical
 * inherited state would compare equal. The monolith had the same annotation for the same reason.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DraughtPhenomenon extends Phenomenon {

    /** The monolith's {@code "draught"}, and the key it has in {@code probability}. */
    public static final String ID = "draught";

    /**
     * What one flame's lifetime is multiplied by while a draught is on. {@code 2} in the shipped
     * file.
     *
     * <p>Read by
     * {@link dev.matswuuu.simulator.beeswarm.natural.DraughtPhenomenonHandler} and written straight
     * into {@link dev.matswuuu.simulator.beeswarm.flame.FlameService#setLifetimeMultiplier(double)},
     * which is why the value here is boxed and bounded: {@code null} would be a
     * {@code NullPointerException} from inside the phenomenon sweep, and a negative would stamp a
     * flame already past its removal time — the monolith's behaviour for the same input, kept.
     *
     * <p>{@code 0} is allowed and means flames die on the sweep that created them. A multiplier is not
     * a probability, so the lower bound is zero and not one.
     */
    @NotNull
    @PositiveOrZero
    private Double flameLifetimeMultiplier = 2.0D;
}