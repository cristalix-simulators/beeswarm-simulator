package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * How much pollen one completed gathering flight is worth — the monolith's
 * {@code bee.getGatherAmount()}.
 *
 * <p>A seam, not a value, and for exactly the reason
 * {@link dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource} is one: the number came out of a
 * per-bee-type entry in {@code bee/beeType.yml}, reached as
 * {@code user.getBees().get(beeIndex).getGatherAmount()}, and none of that is ported.
 * {@link BeeSwarmPlayer.BeeEntry} is a frozen document element holding only {@code type},
 * {@code level} and {@code bond}, so the amount cannot be added to it in this task.
 *
 * <h2>Why this is a second interface rather than a reuse of {@code BeeProductionSource}</h2>
 *
 * <p>Because {@code hive/} is frozen and that interface names one number:
 * {@code productionAmount}. {@code gatherAmount} is a <em>different</em> number from the same
 * {@code beeType.yml} entry — a bee's contribution to a hive batch and what one trip is worth are
 * separate fields there — and routing the gather through a method called
 * {@code productionAmount} would be a lie about what the value is. The two will be answered by one
 * class in the wave that ports the bee types, because the monolith read both off one config entry;
 * until then they are two named seams with two named failures.
 *
 * <p>The refusal reasoning is not repeated here. {@link UnportedBeeGatherAmount} states it once, for
 * this side, and {@link UnportedBeeProduction} states it for the hive side; both point at the same
 * argument rather than making it twice.
 */
@FunctionalInterface
public interface BeeGatherAmountSource {

    /**
     * @param beeIndex the bee's index in {@link BeeSwarmPlayer#getBees()}, which is what
     *                 {@code BeeGatherHandler.handle} is handed — the same index
     *                 {@code ServerBeeHiveHandler} is given, because the bee's slot in the roster is
     *                 both its hive slot and the handle the chain runs on
     * @return what one completed flight is worth, in the same units as a player's pollen
     * @throws IndexOutOfBoundsException if the index names no such bee — the caller's bug, and
     *                                   better named than a silent zero
     */
    double gatherAmount(BeeSwarmPlayer player, int beeIndex);

}
