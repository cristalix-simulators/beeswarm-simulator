package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.stat.range.StatRange;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * One of an {@link AmuletDefinition}'s buff entries: <b>the numbers to roll between</b>, plus
 * <b>how likely it is to be rolled at all</b>.
 *
 * <p>The monolith declared these in one flat entry —
 * {@code AmuletDefinition.Buff} was {@code name}, {@code min}, {@code max} and
 * {@code probability} — and this is the same four facts in two objects, because the platform
 * already has a typed min/max pair and re-declaring one would be a second thing to keep in step
 * with {@code simulator.stat}.
 *
 * <h2>Why the range is nested under {@code range:} rather than inlined</h2>
 *
 * <p>{@link StatRange} is the platform's own {@code (name, type, min, max)} leaf, and it is what
 * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} recognises: the collector
 * descends through {@code dev.matswuuu.simulator} beans until it reaches a {@code Stat} or a
 * {@code StatRange} and stops. A hand-rolled entry holding two bare doubles would have been
 * invisible to it, and {@code amulet.yml} would have become the one stat-granting file in this
 * project that nothing checked — which is the exact failure this slice exists to prevent.
 *
 * <p>It is wrapped rather than inlined because {@code probability} is a different kind of fact
 * from anything inside the range: {@code CONVERT_RATE} with {@code probability: 1} is present on
 * <em>every</em> roll, while {@code WHITE_POLLEN} with no probability is one of the
 * {@code buffsAmount} the roll picks from. Flattening them into one object would have put a
 * "when" next to a "how much", and {@code StatRange} has no field for it that could be added
 * without editing simulator-core.
 *
 * <p><b>{@code probability} is bound and validated but not yet consumed.</b> The roll itself is
 * {@code DefaultAmuletStatHandler} and belongs to the stardust wave; see
 * {@code configs/amulet.yml}'s "WHAT THIS FILE DOES NOT YET DO". Eleven of the 123 entries
 * declare it, and all eleven say {@code 1}.
 *
 * @see AmuletDefinition
 * @see BssAmulet#rescale()
 */
@Data
public class AmuletBuff {

    /**
     * The numbers this buff rolls between, typed. {@code value} is the platform's
     * {@code DoubleRange}, so {@code min} and {@code max} are the monolith's verbatim and
     * {@code DoubleRange.normalize} is the same clamp the monolith's
     * {@code AmuletService.normalizeAmulets} applied by hand.
     */
    @Valid
    @NotNull
    private StatRange<?> range;

    /**
     * The chance the buff is rolled <em>in addition</em> to the {@code buffsAmount} the
     * definition declares. The monolith's field of the same name, defaulting to {@code 0} exactly
     * as a {@code double} does — {@code AntAmulet} and friends simply omitted it.
     */
    private double probability;

}
