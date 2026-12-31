package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Where a bee flies instead of following its owner, as the server planned it.
 *
 * <p>The bee is at each waypoint at that waypoint's tick and moves between consecutive ones along
 * the path {@link BeeMotion#fly} gives. Before the first waypoint it waits at the first, and after
 * the last it stays at the last, so a flight ending at {@link BeeWaypoint.Anchor#FOLLOW} hands the
 * bee back to the swarm, while one ending anywhere else holds it there until the next flight.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BeeFlight {

    /**
     * The hive slot the bee lives in, which identifies it in the swarm.
     */
    @SerializedName("slotId")
    private int slotId;
    @SerializedName("waypoints")
    private List<BeeWaypoint> waypoints = new ArrayList<>();

    /**
     * @param tick the server tick, fractional on the client
     * @return whether the flight has handed the bee back to the swarm by then
     */
    public boolean isFinished(double tick) {
        if (waypoints.isEmpty()) return true;

        BeeWaypoint last = waypoints.get(waypoints.size() - 1);
        return last.getAnchor() == BeeWaypoint.Anchor.FOLLOW && tick >= last.getTick();
    }

    /**
     * @param tick the server tick, fractional on the client
     * @return whether the bee is gathering pollen then: staying on a flower, between two
     * {@link BeeWaypoint.Anchor#FLOWER} waypoints at the same point. Hopping from one flower to the
     * next is not gathering, and neither is waiting on the last waypoint for the next flight.
     */
    public boolean isGathering(double tick) {
        for (int next = 1; next < waypoints.size(); next++) {
            BeeWaypoint from = waypoints.get(next - 1);
            BeeWaypoint to = waypoints.get(next);
            if (tick < from.getTick() || tick >= to.getTick()) continue;

            return from.getAnchor() == BeeWaypoint.Anchor.FLOWER
                    && to.getAnchor() == BeeWaypoint.Anchor.FLOWER
                    && Arrays.equals(from.getPoint(), to.getPoint());
        }
        return false;
    }

    /**
     * @param tick the server tick, fractional on the client
     * @return whether the bee is attacking a mob then: staying beside it, between two
     * {@link BeeWaypoint.Anchor#MOB} waypoints at the same point. Moving from one point around the mob
     * to the next is not attacking.
     */
    public boolean isAttacking(double tick) {
        return attackWaypoint(tick) != null;
    }

    /**
     * Not a bean getter, so Jackson does not write it as a property.
     *
     * @param tick the server tick, fractional on the client
     * @return the waypoint the bee stays at beside the mob it is {@link #isAttacking attacking} then,
     * or {@code null} if it is not attacking
     */
    public BeeWaypoint attackWaypoint(double tick) {
        for (int next = 1; next < waypoints.size(); next++) {
            BeeWaypoint from = waypoints.get(next - 1);
            BeeWaypoint to = waypoints.get(next);
            if (tick < from.getTick() || tick >= to.getTick()) continue;

            boolean attacking = from.getAnchor() == BeeWaypoint.Anchor.MOB
                    && to.getAnchor() == BeeWaypoint.Anchor.MOB
                    && Arrays.equals(from.getPoint(), to.getPoint());
            return attacking ? from : null;
        }
        return null;
    }

    /**
     * @param tick the server tick, fractional on the client
     * @return whether the bee is converting pollen then: staying in its hive slot, between two
     * {@link BeeWaypoint.Anchor#HIVE} waypoints
     */
    public boolean isConverting(double tick) {
        for (int next = 1; next < waypoints.size(); next++) {
            BeeWaypoint from = waypoints.get(next - 1);
            BeeWaypoint to = waypoints.get(next);
            if (tick < from.getTick() || tick >= to.getTick()) continue;

            return from.getAnchor() == BeeWaypoint.Anchor.HIVE && to.getAnchor() == BeeWaypoint.Anchor.HIVE;
        }
        return false;
    }

}
