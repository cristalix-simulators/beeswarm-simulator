package dev.matswuuu.simulator.beeswarm.ability.goo;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code glob}: one glob of goo, dropped on a flower block. Ported from the monolith's
 * {@code hive.bee.ability.goo.Glob}.
 *
 * <p>The monolith's {@code GamePlayerCollectGlobTokenListener} placed a {@code GooSlime} entity of
 * {@link #radius} blocks and reduced the flower's stage — one of the monolith's phenomenon mobs, and this
 * repository has no mobs. {@code radius} is the whole payload and the whole of what Wave 3's
 * listener will need.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Glob extends AbstractAbility {

    /** Blocks from the block that was struck. {@code 3}. */
    private int radius;
}
