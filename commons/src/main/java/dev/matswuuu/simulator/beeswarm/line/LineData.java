package dev.matswuuu.simulator.beeswarm.line;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A straight line the client draws in the world for a while.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LineData {

    /**
     * One end of the line: x, y, z.
     */
    @SerializedName("from")
    private double[] from;
    /**
     * The other end of the line: x, y, z.
     */
    @SerializedName("to")
    private double[] to;
    /**
     * The width of the line in pixels.
     */
    @SerializedName("width")
    private float width;
    /**
     * The color of the line as {@code 0xRRGGBB}.
     */
    @SerializedName("color")
    private int color;
    /**
     * How long the line is drawn, in milliseconds.
     */
    @SerializedName("durationMillis")
    private long durationMillis;

}
