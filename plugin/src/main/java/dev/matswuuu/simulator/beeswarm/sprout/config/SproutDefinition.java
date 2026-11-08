package dev.matswuuu.simulator.beeswarm.sprout.config;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.random.BigNumberRange;
import dev.matswuuu.simulator.rare.HasRarityDefinition;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Data
public class SproutDefinition implements HasRarityDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;
    @NotNull
    private Rarity rarity;
    @Min(0)
    @Max(1)
    private double spawnProbability;
    /**
     * The zone whose non-air blocks are copied into the center of the field the sprout spawns on.
     */
    @NotBlank
    private String templateZone;
    @NotNull
    private BigNumberRange health;
    @NotNull
    private Duration lifetime;
    @NotEmpty
    private Set<@NotNull @Valid SproutReward> rewards;
    /**
     * Additional rewards rolled on top of {@link #rewards}, keyed by field name.
     */
    @NotNull
    private Map<@NotBlank String, @NotEmpty Set<@NotNull @Valid SproutReward>> fieldRewards;

    @Override
    public Rarity getRarity() {
        return rarity;
    }

}
