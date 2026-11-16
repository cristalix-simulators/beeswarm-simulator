package dev.matswuuu.simulator.beeswarm.bee.ability.tornado;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;

/**
 * Summons a tornado where its token lies when its owner collects it. For
 * {@link #getDuration() duration} the tornado travels between random flowers of the field and
 * collects its {@link #getCollectPattern() pattern} around itself every
 * {@link #getCollectInterval() collectInterval}, each flower for its harvest value capped at
 * {@link #getPollenAmount() pollenAmount}, as a tool caps it. The cap grows by
 * {@link #getPollenPerLevelPercent() pollenPerLevelPercent} percent per level of the bee that
 * spawned the token. Every token of the owner the tornado runs into is collected.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TornadoAbility extends BeeAbility {

    public static final String TYPE = "tornado";

    /**
     * The blocks collected, relative to the block the tornado stands in.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * The most pollen taken from one flower's harvest value at bee level 0, before the owner's pollen
     * stat and a critical hit.
     */
    @SerializedName("pollenAmount")
    private BigNumber pollenAmount;
    /**
     * How many percent of {@link #getPollenAmount() pollenAmount} are added per level of the bee that
     * spawned the token: with {@code 5}, a level 10 bee's cap is 50% higher.
     */
    @SerializedName("pollenPerLevelPercent")
    private double pollenPerLevelPercent;
    /**
     * The model the tornado is drawn with. On the server it is an entity model display.
     */
    @SerializedName("tornadoModelDisplay")
    private ModelDisplay tornadoModelDisplay;
    /**
     * Network id of the vanilla living entity type the tornado is sent to its owner as.
     */
    @SerializedName("entityTypeId")
    private int entityTypeId;
    /**
     * How long the tornado lasts.
     */
    @SerializedName("duration")
    private Duration duration;
    /**
     * How fast the tornado travels, in blocks per second.
     */
    @SerializedName("speed")
    private double speed;
    /**
     * The time between two collects of the pattern.
     */
    @SerializedName("collectInterval")
    private Duration collectInterval;
    /**
     * The largest horizontal distance, in blocks, from the tornado to a token it collects.
     */
    @SerializedName("tokenRadius")
    private double tokenRadius;

    /**
     * @return the most pollen taken from one flower for a bee of the level
     */
    public BigNumber getPollenAmount(int beeLevel) {
        return pollenAmount.multiply(1 + pollenPerLevelPercent / 100 * Math.max(0, beeLevel));
    }

}
