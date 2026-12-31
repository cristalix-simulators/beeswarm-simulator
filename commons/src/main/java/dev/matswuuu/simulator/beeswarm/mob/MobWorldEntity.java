package dev.matswuuu.simulator.beeswarm.mob;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.world.WorldEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A mob shown in the world info panel of the teleport menu. The inherited
 * {@code displayName} and {@code display} are the mob's name and model.
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class MobWorldEntity extends WorldEntity {

    public static final String TYPE = "mob";

    /**
     * Where the mob spawns, {@code [x, y, z]}.
     */
    @SerializedName("location")
    private double[] location;

    /**
     * Level of the mob.
     */
    @SerializedName("level")
    private int level;

}