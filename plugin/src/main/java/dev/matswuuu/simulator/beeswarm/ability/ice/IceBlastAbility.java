package dev.matswuuu.simulator.beeswarm.ability.ice;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code ice-blast}. Ported from the monolith's {@code hive.bee.ability.ice.IceBlastAbility}.
 *
 * <h2>Declared, but granted to no bee</h2>
 *
 * <p>{@code beeType.yml} is the file that decides which abilities a bee can produce, and its
 * thirty-one ability names do not include {@code ice-blast} — so in the monolith this ability was
 * configured, bound, indexable and <b>never selectable</b>. That is why it is still here rather
 * than dropped: {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService#select} only ever
 * reaches an ability through a bee's slot, so when {@code beeType.yml} lands this one will be a
 * catalogue entry nothing points at unless that file changes. The same is true of
 * {@code soul-ascender}, {@code soul-reaper} and {@code water}; all four are named here so the
 * next reader does not read four orphan prefixes as four mistakes.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IceBlastAbility extends AbstractAbility {

    /** Blocks of the freeze. {@code 5}. */
    private int radius;

    /** Pollen the blast pays. {@code 7}. */
    private int pollenAmount;

    /**
     * What {@link #pollenAmount} is scaled by per bee level. {@code 0.8}.
     *
     * <p>Not a {@code PercentStat} and not a stat at all: it is a plain config number read by the
     * monolith's {@code PlayerCollectIceBlastTokenListener}, and this platform's
     * {@code StatHolder.calculate} has no place for a per-ability scale factor. It is therefore
     * a field, and the listener multiplies with it.
     */
    private double levelMultiplier;
}
