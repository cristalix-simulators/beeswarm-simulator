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
 * <p>Only the lookup survives into Wave 1, and it is a seam because the other four parts are not
 * this task's: hive slots are explicitly a later wave, and {@code requirePoint("hiveslot")} against
 * the placeholder {@code apiary} map would be a boot-time failure rather than a coordinate. The wave
 * that ports {@code HiveSlotService} implements this; nothing in
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler} changes when
 * it does.
 *
 * <p>The returned {@link V3} is handed straight to {@code bee.setTarget}, which stores it. A
 * returning implementation must therefore either return a fresh instance per call or accept that
 * the target is shared, exactly as {@code EntityBee}'s other accessors do.
 */
@FunctionalInterface
public interface HiveSlotSource {

    /**
     * @throws IndexOutOfBoundsException if the index names no such slot — the caller's bug, and
     *                                   better named than a silent position
     */
    V3 position(int beeIndex);

}
