package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One bee of a swarm, as the server describes it to the owner's client.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SwarmBeeData {

    /**
     * The hive slot the bee lives in, which identifies the bee across swarm updates.
     */
    private int slotId;
    /**
     * Seeds the bee's own motion, see {@link BeeMotion}.
     */
    private long seed;
    /**
     * The bee's model, or {@code null} if it has none and is not drawn.
     */
    private ModelDisplay modelDisplay;
    /**
     * The animation of {@link #modelDisplay} the bee plays while it gathers pollen on a flower, or
     * {@code null} to keep playing the model's own.
     */
    private String gatherAnimation;

}
