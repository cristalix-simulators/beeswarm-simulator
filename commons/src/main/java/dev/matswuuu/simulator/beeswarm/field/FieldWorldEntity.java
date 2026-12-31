package dev.matswuuu.simulator.beeswarm.field;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.world.WorldEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A pollen field shown in the world info panel of the teleport menu. The inherited
 * {@code displayName} and {@code display} are the field's name and texture.
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class FieldWorldEntity extends WorldEntity {

    public static final String TYPE = "field";

    /**
     * Center of the field zone, {@code [x, y, z]}.
     */
    @SerializedName("location")
    private double[] location;

}
