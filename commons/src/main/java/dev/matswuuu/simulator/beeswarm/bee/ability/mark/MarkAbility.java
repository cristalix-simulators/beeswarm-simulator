package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Places a mark on a random flower of the field its token is collected on. While the owner stands in
 * the mark, they get a bonus to stats; each mark of the same ability the owner stands in adds a stack,
 * up to {@link #getMaxStacks() maxStacks}.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MarkAbility extends BeeAbility {

    public static final String TYPE = "mark";

    /**
     * The model the mark is drawn with on the ground.
     */
    @SerializedName("markModelDisplay")
    private ModelDisplay markModelDisplay;
    /**
     * The icon the buff HUD shows for the buff of the mark.
     */
    @SerializedName("buffTextureDisplay")
    private TextureDisplay buffTextureDisplay;
    /**
     * The width of the square the mark covers on x and z, in blocks, centered on its flower.
     */
    @SerializedName("size")
    private double size;
    /**
     * How long the mark lasts at bee level 0.
     */
    @SerializedName("duration")
    private Duration duration;
    /**
     * How much longer the mark lasts per level of the bee that spawned it.
     */
    @SerializedName("perLevelDuration")
    private Duration perLevelDuration;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @SerializedName("stats")
    private Map<String, Double> stats = Collections.emptyMap();
    /**
     * The most stacks standing in overlapping marks gives.
     */
    @SerializedName("maxStacks")
    private int maxStacks = 1;

}
