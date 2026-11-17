package dev.matswuuu.simulator.beeswarm.glitter;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tells the client to sprinkle glitter over a field for {@link #getDurationMillis() durationMillis},
 * starting when the payload arrives. Glitter is known by {@link #getName() name}: a new payload with
 * the same name replaces the glitter being drawn, so using the item on another field moves it, and
 * using it again restarts its time. A payload with no duration removes it.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlitterPayload {

    public static final String CHANNEL = "bss:glitter";

    /**
     * The name of the glitter item, which is also the name of its buff.
     */
    @SerializedName("name")
    private String name;
    /**
     * The lowest corner of the field zone, {@code [x, y, z]}.
     */
    @SerializedName("min")
    private double[] min;
    /**
     * The highest corner of the field zone, {@code [x, y, z]}.
     */
    @SerializedName("max")
    private double[] max;
    /**
     * How long the glitter lasts, in milliseconds.
     */
    @SerializedName("durationMillis")
    private long durationMillis;

}
