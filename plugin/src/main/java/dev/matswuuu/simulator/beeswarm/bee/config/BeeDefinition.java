package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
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
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Data
public class BeeDefinition implements GameObjectDefinition<Bee>, HasRarityDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotNull
    private Rarity rarity;
    @NotNull
    private BeeColor color;
    /**
     * The most pollen the bee takes from one flower: it gathers the flower's harvest value, capped
     * at this amount. The pollen stat and a critical hit scale the result up afterwards, so this
     * caps the base harvest rather than the pollen that ends up in the bag. What the owner's tool
     * harvests is not capped.
     */
    @NotNull
    private BigNumber gatherAmount;
    /**
     * The most pollen the bee takes out of the bag on one conversion trip. A bee with more pollen in
     * the bag than this leaves the rest for the other bees.
     */
    @NotNull
    private BigNumber conversionAmount;
    /**
     * The damage the bee deals to a mob with each strike, see
     * {@link dev.matswuuu.simulator.beeswarm.mob.MobService#hit}. A strike lands once the bee has
     * played {@link #attackAnimation} for {@link #attackAnimationDuration}. A bee cannot damage a mob
     * of a higher level than its own: its strikes miss.
     */
    @NotNull
    private BigNumber damage;
    /**
     * The model the bee is drawn with while it follows its owner. A bee without one still
     * follows on the server but is not drawn.
     */
    private ModelDisplay modelDisplay;
    /**
     * The animation of {@link #modelDisplay} the bee plays while it gathers pollen on a flower. A bee
     * without one keeps playing the model's own animation there.
     */
    private String gatherAnimation = "gather";
    /**
     * The animation of {@link #modelDisplay} the bee plays in its hive slot while it converts pollen.
     * A bee without one keeps playing the model's own animation there.
     */
    private String conversionAnimation = "convert";
    /**
     * How long the bee stays in its hive slot playing {@link #conversionAnimation} before the honey
     * is credited.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration conversionAnimationDuration = Duration.ofMillis(800);
    /**
     * The animation of {@link #modelDisplay} the bee plays beside a mob while it attacks it. A bee
     * without one keeps playing the model's own animation there.
     */
    private String attackAnimation = "attack";
    /**
     * How long the bee stays beside a mob playing {@link #attackAnimation} before its strike lands,
     * which makes it the bee's attack cooldown.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration attackAnimationDuration = Duration.ofSeconds(1);
    /**
     * The abilities the bee can spawn.
     */
    @NotNull
    private Set<@Valid @NotNull BeeAbilityProperties> abilities = Collections.emptySet();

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

}
