package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * How much one bee contributes to a hive conversion batch — the monolith's
 * {@code bee.getProductionAmount()}.
 *
 * <p>A seam, not a value. In the monolith the number came from a per-bee-type entry in
 * {@code bee/beeType.yml} (a legendary diamond bee carried {@code productionAmount: 250}, an
 * ordinary bee a single digit), reached as {@code user.getBees().get(beeIndex).getProductionAmount()}.
 * None of that is here: the bee-type config is a later-wave port, and
 * {@code BeeSwarmPlayer.BeeEntry} is a frozen document element holding only {@code type},
 * {@code level} and {@code bond}, so the production amount cannot be added to it in this task.
 *
 * <p>That is why the amount arrives as a parameter rather than as a constant somewhere in this
 * package. The wave that ports the bee types implements this and supplies the real numbers; nothing
 * in {@link PollenConversionService} changes when it does.
 */
@FunctionalInterface
public interface BeeProductionSource {

    /**
     * @param beeIndex the bee's index in {@link BeeSwarmPlayer#getBees()}, which is what
     *                 {@code BeeHiveHandler.makeHoney} is handed
     * @throws IndexOutOfBoundsException if the index names no such bee — the caller's bug, and
     *                                   better named than a silent zero
     */
    double productionAmount(BeeSwarmPlayer player, int beeIndex);

}
