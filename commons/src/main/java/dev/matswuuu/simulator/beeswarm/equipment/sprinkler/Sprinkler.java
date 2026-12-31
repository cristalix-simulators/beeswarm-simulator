package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;

/**
 * Equipment the player places on a field. Every {@link #getUsageInterval() usageInterval}, a placed
 * sprinkler restores the collected flowers within {@link #getRadius() radius} blocks of it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Sprinkler extends Equipment {

    public static final String TYPE = "sprinkler";

    /**
     * The model a placed sprinkler is drawn with.
     */
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    /**
     * How far from a placed sprinkler flowers are restored, in blocks, on x and z.
     */
    @SerializedName("radius")
    private int radius;
    /**
     * The time between two uses of a placed sprinkler.
     */
    @SerializedName("usageInterval")
    private Duration usageInterval;
    /**
     * The most sprinklers the player can have placed at once.
     */
    @SerializedName("count")
    private int count;

    @Override
    public EquipmentType getEquipmentType() {
        return EquipmentType.SPRINKLER;
    }

}
