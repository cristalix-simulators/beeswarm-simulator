package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.HasRarityDefinition;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.stat.HasStatsDefinition;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BeeDefinition implements GameObjectDefinition<Bee>, HasRarityDefinition, HasStatsDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotNull
    private Rarity rarity;
    @NotNull
    private BigNumber conversionAmount;
    @Valid
    @NotNull
    private StatRangeSet stats;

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
        return "";
    }

    @Override
    public List<String> getExtraDescription() {
        return HasRarityDefinition.super.getExtraDescription();
    }

    @Override
    public Rarity getRarity() {
        return rarity;
    }

    @Override
    public StatRangeSet getStats() {
        return stats;
    }

}
