package dev.matswuuu.simulator.beeswarm.swarm;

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
    private int tick;
    private Anchor anchor;
    /**
     * World coordinates of a {@link Anchor#HIVE}, {@link Anchor#FLOWER} or {@link Anchor#POINT}
     * waypoint, {@code null} for the others, which move with the owner.
     */
    private double[] point;

    public enum Anchor {

        /**
         * The bee's place in the swarm, see {@link BeeMotion#follow}.
         */
        FOLLOW,
        /**
         * The bag on the owner's back, see {@link BeeMotion#bag}.
         */
        BAG,
        /**
         * Inside the bee's hive slot, where it spins while it converts.
         */
        HIVE,
        /**
         * On a flower, where the bee gathers pollen while it stays, see {@link BeeFlight#isGathering}.
         */
        FLOWER,
        /**
         * Wherever the bee was when the server called it back.
         */
        POINT

    }

}
