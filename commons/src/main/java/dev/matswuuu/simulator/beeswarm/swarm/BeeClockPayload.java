package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Heartbeat carrying the server tick, which {@link BeeClock} follows.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BeeClockPayload {

    public static final String CHANNEL = "bss:bee-clock";
    /**
     * Ticks between two heartbeats.
     */
    public static final int INTERVAL_TICKS = 30;

    @SerializedName("tick")
    private int tick;

}
