package dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.gumdrop.GumdropDrop;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Drops free gumdrops around its owner when they collect its token, as a used gumdrop item does but
 * without taking one. Collecting the token off a field does nothing.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GumdropBarrageAbility extends BeeAbility implements GumdropDrop {

    public static final String TYPE = "gumdrop-barrage";

    /**
     * How many gumdrops fall.
     */
    @SerializedName("count")
    private int count;
    /**
     * The largest horizontal distance, in blocks, from the owner to the flower a gumdrop lands on.
     */
    @SerializedName("spreadRadius")
    private double spreadRadius;
    /**
     * The largest distance, in blocks, from a landing flower to a flower its goo blob covers.
     */
    @SerializedName("blobRadius")
    private double blobRadius;
    /**
     * How long the goo stays on a covered flower.
     */
    @SerializedName("gooDuration")
    private Duration gooDuration;
    /**
     * The height, in blocks, a gumdrop falls from.
     */
    @SerializedName("fallHeight")
    private double fallHeight;
    /**
     * How long a gumdrop falls.
     */
    @SerializedName("fallTime")
    private Duration fallTime;
    /**
     * The time between two gumdrops.
     */
    @SerializedName("dropInterval")
    private Duration dropInterval;
    /**
     * Names of the Wada particle textures of a falling gumdrop, one picked at random per gumdrop.
     */
    @SerializedName("textures")
    private List<String> textures = new ArrayList<>();
    /**
     * The size of a falling gumdrop.
     */
    @SerializedName("size")
    private double size;
    /**
     * Name of the Wada particle preset played where a gumdrop lands.
     */
    @SerializedName("splashParticle")
    private String splashParticle;

}
