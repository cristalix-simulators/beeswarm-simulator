package dev.matswuuu.simulator.beeswarm.equipment;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.ItemDisplay;
import lombok.Data;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Data
public abstract class Equipment implements GameObject, HasStats {

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("description")
    private String description;
    @SerializedName("itemDisplay")
    private ItemDisplay itemDisplay;
    @SerializedName("rawStats")
    private Set<Stat> rawStats = new LinkedHashSet<>();

    public abstract EquipmentType getEquipmentType();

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
        return getDisplayStats();
    }

    @Override
    public Display getDisplay() {
        return itemDisplay;
    }

    @Override
    public Collection<Stat> getStats() {
        return rawStats;
    }

    @Override
    public Collection<Stat> getRawStats() {
        return rawStats;
    }

}
