package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.util.UUID;

/**
 * A mark of a {@link MarkAbility} on the ground, drawn for its owner until the server removes it.
 *
 * <p>The mark covers {@code size} blocks around {@code pos} on x and z, and {@code height} blocks up
 * from it, the same box the server gives the mark's stats in.
 */
@Data
public class MarkZoneData implements VisualObjectData {

    public static final String TYPE = "mark-zone";

    @SerializedName("id")
    private UUID id;
    /**
     * The middle of the bottom of the mark: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    /**
     * The rotation of the mark's model: pitch, yaw, roll.
     */
    @SerializedName("rotation")
    private double[] rotation = {};
    @SerializedName("size")
    private double size;
    @SerializedName("height")
    private double height;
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
