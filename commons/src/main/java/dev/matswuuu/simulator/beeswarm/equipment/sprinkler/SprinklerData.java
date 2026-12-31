package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.time.Duration;
import java.util.UUID;

/**
 * A placed {@link Sprinkler}, drawn for its owner until the server removes it.
 *
 * <p>The sprinkler's area is a circle of {@code radius} blocks around {@code pos}, the same one the
 * server restores flowers in. The client splashes particles over it every {@code usageInterval}.
 */
@Data
public class SprinklerData implements VisualObjectData {

    public static final String TYPE = "sprinkler";

    @SerializedName("id")
    private UUID id;
    /**
     * The middle of the bottom of the sprinkler: x, y, z.
     */
    @SerializedName("pos")
    private double[] pos;
    /**
     * The rotation of the sprinkler's model: pitch, yaw, roll.
     */
    @SerializedName("rotation")
    private double[] rotation = {};
    /**
     * In blocks.
     */
    @SerializedName("radius")
    private double radius;
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    /**
     * The time between two particle splashes, the same as between two uses of the sprinkler.
     */
    @SerializedName("usageInterval")
    private Duration usageInterval;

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
