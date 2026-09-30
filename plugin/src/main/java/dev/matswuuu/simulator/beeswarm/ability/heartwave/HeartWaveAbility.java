package dev.matswuuu.simulator.beeswarm.ability.heartwave;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code heart-wave}: the ability with the only <em>derived</em> pair of numbers in the
 * catalogue. Ported from the monolith's {@code hive.bee.ability.heartwave.HeartWaveAbility},
 * methods included.
 *
 * <p>Neither {@link #size} nor {@link #bond} is an amount. {@code size} is a <b>divisor</b>
 * ({@code 3}, with the monolith's comment {@code beeLevel / size}) and {@code bond} is a
 * <b>multiplier</b> ({@code 80}, commented {@code beeLevel * size} — the comment is wrong about the
 * field, and the code says {@code bond * beeLevel}). Both derived methods are ported verbatim
 * rather than left to the listener, so the arithmetic and its two operands stay one artefact.
 *
 * <p>{@link #size(int)}'s {@code Math.max(1, …)} is load-bearing: a bee below level {@code size}
 * would otherwise divide to zero and a zero-sized wave is not a smaller wave, it is an
 * {@link ArithmeticException} further down. It is the floor, not a clamp.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HeartWaveAbility extends AbstractAbility {

    /** The divisor. {@code beeLevel / size}, floored at one wave. */
    private int size;

    /** The multiplier. {@code bond * beeLevel}. */
    private int bond;

    /** {@code Math.max(1, beeLevel / size)}, verbatim. */
    public int getSize(int beeLevel) {
        return Math.max(1, beeLevel / size);
    }

    /** {@code bond * beeLevel}, verbatim. */
    public int getBond(int beeLevel) {
        return bond * beeLevel;
    }
}
