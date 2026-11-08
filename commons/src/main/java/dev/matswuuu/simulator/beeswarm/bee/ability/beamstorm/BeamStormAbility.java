package dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Strikes beams of light at random flowers of the field its owner collects its token on, one every
 * {@link #getBeamInterval() beamInterval}. Each beam collects the flowers around
 * the one it hits. Collecting the token off a field does nothing.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BeamStormAbility extends BeeAbility {

    public static final String TYPE = "beam-storm";

    /**
     * How many beams strike in total.
     */
    @SerializedName("beamCount")
    private int beamCount = 1;
    /**
     * The time between two beams.
     */
    @SerializedName("beamInterval")
    private Duration beamInterval;
    /**
     * The blocks one beam collects, relative to the flower it hits.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are neither hit nor collected.
     */
    @SerializedName("flowerColors")
    private Map<FlowerColor, Double> flowerColors = Collections.emptyMap();

}
