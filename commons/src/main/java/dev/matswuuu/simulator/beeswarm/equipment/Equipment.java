package dev.matswuuu.simulator.beeswarm.equipment;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.passive.HasPassiveAbilities;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.game.IdentifiableGameObject;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.ItemDisplay;
import lombok.Data;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
public abstract class Equipment implements IdentifiableGameObject, HasStats, HasPassiveAbilities {

    @SerializedName("id")
    private UUID id;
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
    /**
     * The abilities that work while the equipment is worn.
     */
    @SerializedName("passiveAbilities")
    private List<PassiveAbility> passiveAbilities = Collections.emptyList();
    /**
     * Whether this is the piece the player wears in its slot.
     */
    @SerializedName("selected")
    private boolean selected;

    public abstract EquipmentType getEquipmentType();

    @Override
    public UUID getId() {
        return id;
    }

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
