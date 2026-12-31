package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Surrounds its owner with an electric field for {@link #getDuration() duration} when they collect
 * its token. While the field lasts, every other ability token of the owner within
 * {@link #getRadius() radius} of them is collected on its own, and the owner has a buff of
 * {@link #getStats() stats}. Collecting it again while the field lasts restarts the duration and adds
 * a stack to the buff, up to {@link #getMaxStacks() maxStacks}.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ElectricFieldAbility extends BeeAbility {

    public static final String TYPE = "electric-field";

    /**
     * How far from the owner, in blocks, the field collects tokens.
     */
    @SerializedName("radius")
    private double radius;
    /**
     * How long the field and its buff last after the last collect.
     */
    @SerializedName("duration")
    private Duration duration;
    /**
     * The icon the buff HUD shows for the buff of the field.
     */
    @SerializedName("buffTextureDisplay")
    private TextureDisplay buffTextureDisplay;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @SerializedName("stats")
    private Map<String, Double> stats = Collections.emptyMap();
    /**
     * The most stacks the buff reaches; further collects only restart the duration.
     */
    @SerializedName("maxStacks")
    private int maxStacks = 1;

}
