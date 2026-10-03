package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.util.V3;

/**
 * Where hive slot {@code beeIndex} is, in world coordinates.
 *
 * <p>The monolith's {@code HiveSlotService} built this list once at startup from the
 * {@code hiveslot} world points of the starting world — {@code gameWorldService.getPoints(startWorld,
 * "hiveslot")} — then sorted it by height, turned each point into a {@code Location} with a yaw
 * from the point's tag, replaced the block with a barrier, and indexed into it. The
 * {@link BeeSwarmPlayer#getBees() bee index} is the index into that sorted list, and a converting
 * bee orbits {@code position(beeIndex)}.
 *
 * <p>Only the lookup survives, and it is a seam because the other four parts are not this slice's:
 * the barrier blocks, the item frames, the yaw-from-tag and the two push listeners are all either
 * world mutations or render, and the client that would show them is a stub. The lookup itself was
 * originally a refusal — {@code requirePoint("hiveslot")} against a placeholder map would have been
 * a boot-time failure rather than a coordinate — and became real when {@code configs/world.yml}
 * declared the apiary world. What replaced the refusal is
 * {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots}, which reads the point and degrades to
 * an empty list rather than throwing, so nothing in
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler} changed shape
 * when it did.
 *
 * <p>The returned {@link V3} is handed straight to {@code bee.setTarget}, which stores it. A
 * returning implementation must therefore either return a fresh instance per call or accept that
 * the target is shared, exactly as {@code EntityBee}'s other accessors do.
 *
 * <p><b>A bare {@link V3} is this interface's whole world story, and it is settled by there being
 * one world in the index space.</b> {@link #position(int)} says nothing about which world a slot is
 * in, so an implementation that gathered points from several worlds would hand bee {@code i} the
 * coordinates of a slot in a world it is not standing in, with nothing to notice. That was recorded
 * here as an undetectable hazard for the hive-slot slice, and it no longer is:
 * {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots} now reads the <b>starting</b> world
 * only — the monolith's own world, and the one {@code configs/world.yml}'s
 * {@code startingWorldId} names — so there is no second world's coordinates to reach for. The
 * interface stays world-free on purpose: the fix belongs in the implementation's choice of world,
 * not in widening every call site.
 *
 * <p>The comparison to hold onto is
 * {@link dev.matswuuu.simulator.beeswarm.hive.HiveZone}, which <em>does</em> carry a
 * {@code worldId}: a conversion zone is a box a player stands in and is matched against a live
 * player position, so a cross-world match there would let somebody convert at a hive that is not
 * theirs. A slot is only ever flown to, and
 * {@link dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots} says what that costs when the list is
 * too short.
 */
@FunctionalInterface
public interface HiveSlotSource {

    /**
     * @throws IndexOutOfBoundsException if the index names no such slot — the caller's bug, and
     *                                   better named than a silent position
     */
    V3 position(int beeIndex);

}
