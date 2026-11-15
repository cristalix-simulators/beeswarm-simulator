package dev.matswuuu.simulator.beeswarm.passive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;

/**
 * Leaves goo on the flowers its owner walks on.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GooTrailPassiveAbility extends PassiveAbility {

    public static final String TYPE = "goo-trail";

    /**
     * The blocks goo is left on, relative to the block the owner stands in.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * How long the goo stays on a flower.
     */
    @SerializedName("lifetime")
    private Duration lifetime;

}
