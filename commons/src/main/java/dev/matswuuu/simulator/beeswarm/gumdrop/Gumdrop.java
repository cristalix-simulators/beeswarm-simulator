package dev.matswuuu.simulator.beeswarm.gumdrop;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Data
public class Gumdrop implements GameObject, CountableItem, GumdropDrop {

    public static final String TYPE = "gumdrop";

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("description")
    private String description;
    @SerializedName("textureDisplay")
    private TextureDisplay textureDisplay;
    /**
     * How many gumdrops one use drops.
     */
    @SerializedName("count")
    private int count;
    /**
     * The largest horizontal distance, in blocks, from the user to the flower a gumdrop lands on.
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
     * The time between two gumdrops of one use.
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
    @SerializedName("quantity")
    private BigNumber quantity;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    @Override
    public BigNumber getQuantity() {
        return quantity;
    }

    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity;
    }

}
