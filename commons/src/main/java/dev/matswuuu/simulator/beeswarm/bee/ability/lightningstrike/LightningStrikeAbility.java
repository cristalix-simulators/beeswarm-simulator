package dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Strikes lightning where its token lies when its owner collects it. The lightning collects the
 * flowers of its {@link #getCollectPattern() pattern} around the token, each for its harvest value
 * capped at {@link #getPollenAmount() pollenAmount}, as a tool caps it. The cap grows by
 * {@link #getPollenPerLevelPercent() pollenPerLevelPercent} percent per level of the bee that
 * spawned the token.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LightningStrikeAbility extends BeeAbility {

    public static final String TYPE = "lightning-strike";

    /**
     * The blocks collected, relative to the block the token lies in.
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
     * @return the most pollen taken from one flower for a bee of the level
     */
    public BigNumber getPollenAmount(int beeLevel) {
        return pollenAmount.multiply(1 + pollenPerLevelPercent / 100 * Math.max(0, beeLevel));
    }

}
