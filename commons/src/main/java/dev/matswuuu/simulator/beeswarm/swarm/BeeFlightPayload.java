package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Flights the server just planned, sent the tick it planned them, and every flight still under
 * way whenever the swarm is resent.
 *
 * <p>A flight replaces whatever flight its bee had, and a bee missing from the payload keeps its
 * own. Flights are never cancelled, only replaced: a bee called back gets a flight that ends at
 * {@link BeeWaypoint.Anchor#FOLLOW}.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BeeFlightPayload {

    public static final String CHANNEL = "bss:bee-flight";

    /**
     * The server tick when the flights were sent, so it also sets the client's clock.
     */
    @SerializedName("tick")
    private int tick;
    @SerializedName("flights")
    private List<BeeFlight> flights = new ArrayList<>();

}
