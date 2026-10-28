package dev.matswuuu.simulator.beeswarm.hive.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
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

}
