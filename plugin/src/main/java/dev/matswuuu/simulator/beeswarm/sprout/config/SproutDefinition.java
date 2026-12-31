package dev.matswuuu.simulator.beeswarm.sprout.config;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.random.BigNumberRange;
import dev.matswuuu.simulator.random.IntRange;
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
     * Minecraft world time window, in ticks of the day ({@code 0..23999}, both ends inclusive), during
     * which the sprout can grow by itself on a field of that world. A range with {@code min > max}
     * wraps around midnight, e.g. {@code 22000..2000}.
     */
    @NotNull
    private IntRange spawnTime = new IntRange(0, 23999);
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

    /**
     * Whether the world time of day falls into {@link #spawnTime}.
     *
     * @param dayTime world time of day in ticks, {@code 0..23999}
     */
    public boolean canSpawnAt(long dayTime) {
        int min = spawnTime.getMin();
        int max = spawnTime.getMax();
        return min <= max
                ? dayTime >= min && dayTime <= max
                : dayTime >= min || dayTime <= max;
    }

}
