package dev.matswuuu.simulator.beeswarm.bee;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.HasRarity;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Data
public class Bee implements GameObject, HasRarity {

    public static final String TYPE = "bee";

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("rarity")
    private Rarity rarity;
    @SerializedName("color")
    private BeeColor color;
    @SerializedName("gatherAmount")
    private BigNumber gatherAmount;
    @SerializedName("conversionAmount")
    private BigNumber conversionAmount;
    @SerializedName("damage")
    private BigNumber damage;
    @SerializedName("xp")
    private BigNumber xp;
    @SerializedName("level")
    private int level;
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    @SerializedName("gatherAnimation")
    private String gatherAnimation;
    @SerializedName("conversionAnimation")
    private String conversionAnimation;
    @SerializedName("conversionAnimationDuration")
    private Duration conversionAnimationDuration;
    @SerializedName("attackAnimation")
    private String attackAnimation;
    @SerializedName("attackAnimationDuration")
    private Duration attackAnimationDuration;
    @SerializedName("abilities")
    private List<BeeAbility> abilities = Collections.emptyList();

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDisplayNameColor() {
        return HasRarity.super.getDisplayNameColor();
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public List<String> getExtraDescription() {
        return HasRarity.super.getExtraDescription();
    }

    @Override
    public Display getDisplay() {
        return modelDisplay;
    }

    @Override
    public Rarity getRarity() {
        return rarity;
    }

}
