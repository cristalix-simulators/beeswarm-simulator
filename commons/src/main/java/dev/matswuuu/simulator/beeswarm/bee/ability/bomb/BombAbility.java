package dev.matswuuu.simulator.beeswarm.bee.ability.bomb;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Collections;
import java.util.Map;

/**
 * Collects the flowers around its owner when they collect its token.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BombAbility extends BeeAbility {

    public static final String TYPE = "bomb";

    /**
     * The blocks collected, relative to the block the owner stands in.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are not collected.
     */
    @SerializedName("flowerColors")
    private Map<FlowerColor, Double> flowerColors = Collections.emptyMap();

}
