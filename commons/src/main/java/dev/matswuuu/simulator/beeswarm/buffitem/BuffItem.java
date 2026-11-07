package dev.matswuuu.simulator.beeswarm.buffitem;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A consumable that gives its user a timed buff of its stats. Using it again while the buff lasts
 * adds a stack, up to {@link #getMaxStacks() maxStacks}, and restarts the duration.
 */
@Data
public class BuffItem implements GameObject, CountableItem, HasStats {

    public static final String TYPE = "buff-item";

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("description")
    private String description;
    @SerializedName("textureDisplay")
    private TextureDisplay textureDisplay;
    /**
     * The stats one stack of the buff gives.
     */
    @SerializedName("rawStats")
    private Set<Stat> rawStats = new LinkedHashSet<>();
    /**
     * How long the buff lasts after the last use.
     */
    @SerializedName("duration")
    private Duration duration;
    /**
     * The most stacks the buff reaches; further uses only restart the duration.
     */
    @SerializedName("maxStacks")
    private int maxStacks = 1;
    /**
     * Names of the buff items that cannot be used while this item's buff is active.
     */
    @SerializedName("unusable")
    private List<String> unusable = new ArrayList<>();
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
    public List<String> getExtraDescription() {
        List<String> descriptions = new ArrayList<>(getDisplayStats());
        descriptions.add(SimulatorI18n.of(SimulatorI18n.BOOSTER_DURATION, TimeUtils.formatDuration(duration)));
        return descriptions;
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    @Override
    public Collection<Stat> getStats() {
        return rawStats;
    }

    @Override
    public Collection<Stat> getRawStats() {
        return rawStats;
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
