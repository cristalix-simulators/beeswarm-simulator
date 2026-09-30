package dev.matswuuu.simulator.beeswarm.ability.flowertsunami;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code flower-tsunami}: regrow every flower in a radius for a duration, both scaling with the
 * bee's level. Ported from the monolith's
 * {@code hive.bee.ability.flowertsunami.FlowerTsunamiAbility}, methods included.
 *
 * <h2>Both derivations divide by two, and that is not a typo to fix</h2>
 *
 * <pre>{@code
 *     getRadius(beeLevel)   -> (baseRadius   + radiusPerLevel   * beeLevel) / 2
 *     getDuration(beeLevel) -> (long) ((baseDuration + durationPerLevel * beeLevel) * 1_000)
 * }</pre>
 *
 * <p>The radius is halved and the duration is not — the duration is converted to milliseconds by
 * the {@code 1_000}, which is the {@code * 1000} the monolith's
 * {@code AbstractAbility.getDuration0()} applied again to every ability's {@code duration}. So
 * {@code duration: 3} means three seconds on the {@code getDuration0()} path and
 * {@code (3 + 0.3 × level) × 1000} milliseconds on this one, which are the same thing.
 *
 * <p>The {@code / 2} on the radius has no such explanation and is kept verbatim. The monolith ran
 * the same two lines on the client and the server, so a change would have desynchronised them —
 * see {@code BssTool.pattern}, which is opaque for the same reason.
 *
 * <p><b>The listener cannot be ported anyway</b>: regrowing a flower means writing
 * {@code FlowerBlock}'s {@code value}, and the only mutator {@link
   dev.matswuuu.simulator.beeswarm.field.FieldService}
 * exposes is {@code increase()} — which is the regrowth <em>schedule</em>, still unscheduled
 * (see its class comment), not a "make this block worth X" call.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FlowerTsunamiAbility extends AbstractAbility {

    /** Radius at bee level zero, before the {@code / 2}. {@code 3}. */
    private double baseRadius;

    /** Radius added per bee level. {@code 0.5}. */
    private double radiusPerLevel;

    /** Duration in seconds at bee level zero. {@code 5}. */
    private double baseDuration;

    /** Seconds added per bee level. {@code 0.3}. */
    private double durationPerLevel;

    /** {@code (baseRadius + radiusPerLevel * beeLevel) / 2}, verbatim, {@code / 2} included. */
    public double getRadius(int beeLevel) {
        return (baseRadius + radiusPerLevel * beeLevel) / 2;
    }

    /** {@code (long) ((baseDuration + durationPerLevel * beeLevel) * 1_000)}, verbatim. */
    public long getDuration(int beeLevel) {
        return (long) ((baseDuration + durationPerLevel * beeLevel) * 1_000);
    }
}
