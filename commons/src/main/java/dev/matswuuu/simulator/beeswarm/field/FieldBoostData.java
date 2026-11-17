package dev.matswuuu.simulator.beeswarm.field;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.visual.VisualObjectData;
import lombok.Data;

import java.util.UUID;

/**
 * A field boosted by a boost item (glitter, dice), drawn for the player who used it as glitter
 * sprinkled over the field for as long as the server shows it.
 *
 * <p>It is a world visual object, so the core sends it only while the player has the chunk of the
 * field's center loaded in the field's world, and removes it when they leave that world.
 */
@Data
public class FieldBoostData implements VisualObjectData {

    public static final String TYPE = "field-boost";

    @SerializedName("id")
    private UUID id;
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
