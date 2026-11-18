package dev.matswuuu.simulator.beeswarm.swarm;

/**
 * Tells where the entities that {@link BeeWaypoint#tracksEntity() tracking waypoints} move with are
 * now, see {@link BeeMotion#fly}.
 */
@FunctionalInterface
public interface EntityTracker {

    /**
     * Knows no entity, so every tracking waypoint stays where it was planned.
     */
    EntityTracker NONE = (entityId, out) -> false;

    /**
     * @param entityId the entity's id
     * @param out      receives the x, y and z of the entity's feet
     * @return {@code false} if the entity is not known, leaving {@code out} unchanged
     */
    boolean locate(int entityId, double[] out);

}
