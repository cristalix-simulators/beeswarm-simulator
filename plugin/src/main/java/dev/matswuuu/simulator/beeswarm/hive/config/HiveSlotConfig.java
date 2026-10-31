package dev.matswuuu.simulator.beeswarm.hive.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class HiveSlotConfig {

    @NotEmpty
    private Set<@Valid @NonNull HiveSlotDefinition> slots;
    /**
     * Slots unlocked for every player, counted per world and slot id.
     */
    @Min(0)
    private int initialSlotsCount;
    /**
     * Name of the bee definition used to populate every newly created slot.
     */
    @NotBlank
    private String initBeeName;
    /**
     * Names of the world zones where hive bees convert the standing player's pollen into honey.
     */
    @NotNull
    private Set<@NotBlank String> conversionZones;

}
