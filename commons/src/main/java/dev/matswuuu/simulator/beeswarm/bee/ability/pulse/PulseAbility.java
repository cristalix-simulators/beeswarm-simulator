package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Fires a pulse from its token that hops between the owner's bees of one {@link #getBeeColor() color},
 * one hop every {@link #getHopInterval() hopInterval}. Every bee it hits collects the flowers around
 * itself. The pollen grows by {@link #getPerLevelBonus() perLevelBonus} per level of the bee that
 * spawned the token.
 *
 * <p>Each kind of pulse is its own subclass, because abilities are told apart by class.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public abstract class PulseAbility extends BeeAbility {

    /**
     * The color of the bees the pulse hops between.
     */
    @SerializedName("beeColor")
    private final BeeColor beeColor;
    /**
     * The most bees the pulse hits. It hits every bee once at most.
     */
    @SerializedName("maxHops")
    private int maxHops = 1;
    /**
     * How far, in blocks, the pulse can hop from where it is to the next bee.
     */
    @SerializedName("hopRange")
    private double hopRange;
    /**
     * How long one hop takes.
     */
    @SerializedName("hopInterval")
    private Duration hopInterval;
    /**
     * The blocks collected at every bee hit, relative to the block the bee is in.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are not collected.
     */
    @SerializedName("flowerColors")
    private Map<FlowerColor, Double> flowerColors = Collections.emptyMap();
    /**
     * The share the collected pollen grows by per level of the bee that spawned the token: with
     * {@code 0.05}, a level 10 bee collects 50% more.
     */
    @SerializedName("perLevelBonus")
    private double perLevelBonus;

    protected PulseAbility(BeeColor beeColor) {
        this.beeColor = beeColor;
    }

    /**
     * @return the share of a flower's pollen a pulse of a bee of the level collects from a flower of
     * the color, {@code 0} for colors it does not collect
     */
    public double getShare(FlowerColor color, int beeLevel) {
        Double share = flowerColors.get(color);
        if (share == null || share <= 0) return 0;

        return share * (1 + perLevelBonus * Math.max(0, beeLevel));
    }

}
