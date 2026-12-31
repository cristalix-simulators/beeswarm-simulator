package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.util.UUID;

/**
 * A spike of the vicious bee, drawn by the client until the server removes it.
 *
 * <p>A spike growing out of the ground stands at {@link #pos} from the start, playing its model's own
 * animation. A thrown spike flies from {@link #from} to {@link #pos} along an arc over
 * {@link #flightMillis}, counted from when the client receives it, and stays there.
 */
@Data
public class ViciousBeeSpikeData implements VisualObjectData {

    public static final String TYPE = "vicious-bee-spike";

    @SerializedName("id")
    private UUID id;
    /**
     * Where the spike stands, the middle of its bottom: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    /**
     * Where a thrown spike flies from: x, y, z. Empty for a spike growing out of the ground.
     */
    @SerializedName("from")
    private double[] from = {};
    /**
     * How long a thrown spike flies, {@code 0} for a spike growing out of the ground.
     */
    @SerializedName("flightMillis")
    private long flightMillis;
    /**
     * How far above the higher of {@link #from} and {@link #pos} the arc of a thrown spike peaks, in
     * blocks.
     */
    @SerializedName("arcHeight")
    private double arcHeight;
    /**
     * Which way the spike's model faces, in degrees.
     */
    @SerializedName("yaw")
    private double yaw;
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getKey() {
        return null;
    }

}
