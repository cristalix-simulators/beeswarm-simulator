package dev.matswuuu.simulator.beeswarm.equipment.config;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.stat.HasStatsDefinition;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
public abstract class EquipmentDefinition implements GameObjectDefinition<Equipment>, HasStatsDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String description;
    @Valid
    @NotNull
    private BukkitItemDisplay itemDisplay;
    @Valid
    @NotNull
    private StatRangeSet stats;
    /**
     * The abilities that work while the equipment is worn.
     */
    @NotNull
    private List<@Valid @NotNull PassiveAbility> passiveAbilities = Collections.emptyList();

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
    public StatRangeSet getStats() {
        return stats;
    }

}
