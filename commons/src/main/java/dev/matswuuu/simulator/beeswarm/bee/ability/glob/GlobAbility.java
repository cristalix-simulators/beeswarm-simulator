package dev.matswuuu.simulator.beeswarm.bee.ability.glob;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;

/**
 * Covers a blob of flowers around its token with goo when its owner collects the token. Collecting
 * the token off a field does nothing.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GlobAbility extends BeeAbility {

    public static final String TYPE = "glob";

    /**
     * The largest distance, in blocks, from the blob's center flower to a flower it covers.
     */
    @SerializedName("blobRadius")
    private double blobRadius;
    /**
     * How long the goo stays on a covered flower.
     */
    @SerializedName("gooDuration")
    private Duration gooDuration;
    /**
     * Name of the Wada particle preset played at the blob's center.
     */
    @SerializedName("splashParticle")
    private String splashParticle;

}
