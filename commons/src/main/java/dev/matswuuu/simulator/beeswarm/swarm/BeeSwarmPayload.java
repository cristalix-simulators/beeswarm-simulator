package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * The owner's whole swarm, sent when the client's mods load and whenever the roster changes.
 *
 * <p>The order of {@link #bees} is each bee's place in the swarm, which {@link BeeMotion} spreads
 * around the owner, so the client must keep it.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BeeSwarmPayload {

    public static final String CHANNEL = "bss:bee-swarm";

    /**
     * The server tick when the swarm was sent, so it also sets the client's clock.
     */
    @SerializedName("tick")
    private int tick;
    @SerializedName("bees")
    private List<SwarmBeeData> bees = new ArrayList<>();

}
