package dev.matswuuu.simulator.beeswarm.sprout.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class SproutConfig {

    @NotEmpty
    private Set<@Valid @NonNull SproutDefinition> sprouts;
    /** How many of the top damage dealers are rewarded when a sprout is defeated. */
    @Min(1)
    private int rewardedDamagers;
    /** Share of every rolled reward that goes to the summoner instead of the damage dealer. */
    @DecimalMin("0")
    @DecimalMax("1")
    private double summonerShare;

}
