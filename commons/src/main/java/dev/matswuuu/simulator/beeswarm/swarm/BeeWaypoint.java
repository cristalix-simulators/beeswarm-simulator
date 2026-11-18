package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Where a flying bee is at one server tick, see {@link BeeFlight}.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BeeWaypoint {

    /**
     * The server tick the bee is here.
     */
    @SerializedName("tick")
    private int tick;
    @SerializedName("anchor")
    private Anchor anchor;
    /**
     * World coordinates of a {@link Anchor#HIVE}, {@link Anchor#FLOWER},
     * {@link Anchor#MOB} or {@link Anchor#POINT} waypoint, {@code null} for the
     * others, which move with the owner.
     */
    @SerializedName("point")
    private double[] point;
    /**
     * The id of the entity a {@link Anchor#MOB} waypoint moves with, meaningful only with an
     * {@link #origin}.
     */
    @SerializedName("entityId")
    private int entityId;
    /**
     * Where the {@link #entityId entity} stood when {@link #point} was worked out, {@code null} for a
     * waypoint that does not move with an entity. The waypoint is at {@link #point} shifted by
     * however far the entity has moved from here since, see {@link BeeMotion#fly}.
     */
    @SerializedName("origin")
    private double[] origin;

    public BeeWaypoint(int tick, Anchor anchor, double[] point) {
        this(tick, anchor, point, 0, null);
    }

    /**
     * @param point    where the bee is beside the entity, in world coordinates
     * @param entityId the entity the waypoint moves with
     * @param origin   where the entity stands now, which {@code point} was worked out from
     * @return a {@link Anchor#MOB} waypoint that moves with the entity
     */
    public static BeeWaypoint mob(int tick, double[] point, int entityId, double[] origin) {
        return new BeeWaypoint(tick, Anchor.MOB, point, entityId, origin);
    }

    /**
     * Not a bean getter, so Jackson does not write it as a property.
     *
     * @return whether the waypoint moves with an entity
     */
    public boolean tracksEntity() {
        return origin != null;
    }

    public enum Anchor {

        /**
         * The bee's place in the swarm, see {@link BeeMotion#follow}.
         */
        @SerializedName("FOLLOW")
        FOLLOW,
        /**
         * The bag on the owner's back, see {@link BeeMotion#bag}.
         */
        @SerializedName("BAG")
        BAG,
        /**
         * Inside the bee's hive slot, where it plays its conversion animation
         * while it converts, see {@link BeeFlight#isConverting}.
         */
        @SerializedName("HIVE")
        HIVE,
        /**
         * On a flower, where the bee gathers pollen while it stays, see
         * {@link BeeFlight#isGathering}.
         */
        @SerializedName("FLOWER")
        FLOWER,
        /**
         * Beside a mob, where the bee plays its attack animation while it
         * stays, see {@link BeeFlight#isAttacking}.
         */
        @SerializedName("MOB")
        MOB,
        /**
         * Wherever the bee was when the server called it back.
         */
        @SerializedName("POINT")
        POINT

    }

}
