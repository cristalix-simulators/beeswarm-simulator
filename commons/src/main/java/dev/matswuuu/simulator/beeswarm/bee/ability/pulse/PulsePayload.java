package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * A pulse the client draws hopping from {@link #getFrom() from} to the owner's bees in the slots
 * {@link #getSlotIds() slotIds}, in order, one hop every {@link #getHopMillis() hopMillis}, starting
 * when the payload arrives. The server collects the flowers at a bee when the pulse reaches it.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PulsePayload {

    public static final String CHANNEL = "bss:pulse";

    /**
     * The color of the bees the pulse hops between, which also colors the pulse.
     */
    @SerializedName("beeColor")
    private BeeColor beeColor;
    /**
     * Where the pulse starts: x, y, z.
     */
    @SerializedName("from")
    private double[] from;
    /**
     * The hive slots of the bees the pulse hits, in the order it hits them.
     */
    @SerializedName("slotIds")
    private List<Integer> slotIds = new ArrayList<>();
    /**
     * How long one hop takes, in milliseconds.
     */
    @SerializedName("hopMillis")
    private long hopMillis;

}
