package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.HasRarityDefinition;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.stat.HasStatsDefinition;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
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
    /**
     * The model the bee is drawn with while it follows its owner. A bee without one still
     * follows on the server but is not drawn.
     */
    private ModelDisplay modelDisplay;
    /**
     * The animation of {@link #modelDisplay} the bee plays while it gathers pollen on a flower. A bee
     * without one keeps playing the model's own animation there.
     */
    private String gatherAnimation;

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
    public Display getDisplay() {
        return modelDisplay;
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
