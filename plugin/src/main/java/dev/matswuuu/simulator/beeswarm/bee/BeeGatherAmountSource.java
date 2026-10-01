package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * How much pollen one completed gathering flight is worth — the monolith's
 * {@code bee.getGatherAmount()}.
 *
 * <p>A seam, not a value: the number came out of a per-bee-type entry in {@code bee/beeType.yml},
 * reached as {@code user.getBees().get(beeIndex).getGatherAmount()}, and
 * {@link BeeSwarmPlayer.BeeEntry} is a frozen document element holding only {@code type}, {@code level}
 * and {@code bond} — so the amount cannot be added to it, and it has to be resolved by name through
 * the catalogue.
 *
 * <h2>Why this is a second interface rather than a reuse of {@code BeeProductionSource}</h2>
 *
 * <p>Because {@code hive/} is frozen and that interface names one number:
 * {@code productionAmount}. {@code gatherAmount} is a <em>different</em> number from the same
 * {@code beeType.yml} entry — a bee's contribution to a hive batch and what one trip is worth are
 * separate fields there — and routing the gather through a method called
 * {@code productionAmount} would be a lie about what the value is.
 *
 * <p><b>Both are answered by one class now, and this is the note that said they would be.</b>
 * {@link BeeTypeAmounts} implements this and
 * {@link dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource}, because the monolith read both
 * numbers off one {@code BeeType} record through one curve ({@code BeeUtil.getAmount}). Two
 * interfaces and one answer is the shape the data actually has; two interfaces and two refusals was
 * the shape the <em>gap</em> had.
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
