package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A mark of a {@link MarkAbility} the player just placed. The client draws it until its lifetime
 * runs out; it is never removed early.
 *
 * <p>The mark covers {@code size} blocks around {@code pos} on x and z, and {@code height} blocks up
 * from it, the same box the server gives the mark's stats in.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MarkAddPayload {

    public static final String CHANNEL = "bss:mark-add";

    /**
     * The middle of the bottom of the mark: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    @SerializedName("size")
    private double size;
    @SerializedName("height")
    private double height;
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    /**
     * How long the mark lasts from when it is received, in milliseconds.
     */
    @SerializedName("lifetime")
    private long lifetime;

}
