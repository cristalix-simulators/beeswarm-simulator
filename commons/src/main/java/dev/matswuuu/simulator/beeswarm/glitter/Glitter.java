package dev.matswuuu.simulator.beeswarm.glitter;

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
 * A consumable that boosts the field its user stands on: it gives them a timed buff of its stats
 * that only counts while they stand on that field. The buff never stacks; using the item again
 * restarts the duration, and using it on another field moves the buff there.
 */
@Data
public class Glitter implements GameObject, CountableItem, HasStats {

    public static final String TYPE = "glitter";

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("description")
    private String description;
    @SerializedName("textureDisplay")
    private TextureDisplay textureDisplay;
    /**
     * The stats the buff gives while its user stands on the boosted field.
     */
    @SerializedName("rawStats")
    private Set<Stat> rawStats = new LinkedHashSet<>();
    /**
     * How long the buff lasts after the last use.
     */
    @SerializedName("duration")
    private Duration duration;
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
        descriptions.add("§7Действует только на поле, где был использован");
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
