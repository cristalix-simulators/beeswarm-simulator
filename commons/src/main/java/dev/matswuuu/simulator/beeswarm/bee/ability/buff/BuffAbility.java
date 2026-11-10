package dev.matswuuu.simulator.beeswarm.bee.ability.buff;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Gives its owner a timed buff of stats when they collect its token. Collecting it again while the
 * buff lasts adds a stack, up to {@link #getMaxStacks() maxStacks}, and restarts the duration.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BuffAbility extends BeeAbility {

    public static final String TYPE = "buff";

    /**
     * The icon the buff HUD shows for the buff.
     */
    @SerializedName("buffTextureDisplay")
    private TextureDisplay buffTextureDisplay;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @SerializedName("stats")
    private Map<String, Double> stats = Collections.emptyMap();
    /**
     * How long the buff lasts after its last collect.
     */
    @SerializedName("duration")
    private Duration duration;
    /**
     * The most stacks the buff reaches; further collects only restart the duration.
     */
    @SerializedName("maxStacks")
    private int maxStacks = 1;

}
