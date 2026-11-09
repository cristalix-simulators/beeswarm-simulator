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
