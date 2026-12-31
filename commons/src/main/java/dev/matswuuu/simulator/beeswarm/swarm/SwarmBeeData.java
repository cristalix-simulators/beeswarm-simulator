package dev.matswuuu.simulator.beeswarm.swarm;

import com.google.gson.annotations.SerializedName;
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
    @SerializedName("slotId")
    private int slotId;
    /**
     * Seeds the bee's own motion, see {@link BeeMotion}.
     */
    @SerializedName("seed")
    private long seed;
    /**
     * The bee's model, or {@code null} if it has none and is not drawn.
     */
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    /**
     * The animation of {@link #modelDisplay} the bee plays while it gathers pollen on a flower, or
     * {@code null} to keep playing the model's own.
     */
    @SerializedName("gatherAnimation")
    private String gatherAnimation;
    /**
     * The animation of {@link #modelDisplay} the bee plays in its hive slot while it converts pollen,
     * or {@code null} to keep playing the model's own.
     */
    @SerializedName("conversionAnimation")
    private String conversionAnimation;
    /**
     * The animation of {@link #modelDisplay} the bee plays beside a mob while it attacks it, or
     * {@code null} to keep playing the model's own.
     */
    @SerializedName("attackAnimation")
    private String attackAnimation;

}
