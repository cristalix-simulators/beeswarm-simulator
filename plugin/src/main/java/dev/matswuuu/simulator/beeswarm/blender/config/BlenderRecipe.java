package dev.matswuuu.simulator.beeswarm.blender.config;

import dev.matswuuu.simulator.number.BigNumber;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * One item the blender crafts. Listed under {@code recipes} in the blender config.
 * <pre>
 * recipes:
 * - itemName: royal-jelly
 *   craftDuration: PT15M
 *   ingredients:
 *     honey: 50000
 *     treat: 10
 *   speedupPrice:
 *     ticket: 1
 *   speedupQuantity: 2
 * </pre>
 *
 * <p>Items are crafted one after another, so {@code n} items take {@code craftDuration * n} and
 * cost {@code ingredients * n}. Finishing the unfinished ones at once costs
 * {@code speedupPrice * ceil(unfinished / speedupQuantity)}: crafting 10 with
 * {@code speedupQuantity: 2} costs {@code speedupPrice * 5}.
 */
@Data
public class BlenderRecipe {

    /**
     * The name of the crafted item, which also identifies the recipe, so it is unique across recipes.
     * A countable item is given as one stack, any other item one per crafted item.
     */
    @NotBlank
    private String itemName;
    /**
     * How long crafting one item takes.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration craftDuration;
    /**
     * Countable items, resources included, crafting one item takes, by name.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull BigNumber> ingredients;
    /**
     * Countable items, resources included, paid per {@link #speedupQuantity} unfinished items to finish
     * them instantly, by name. Empty if the recipe cannot be sped up.
     */
    @NotNull
    private Map<@NotBlank String, @NotNull BigNumber> speedupPrice = Collections.emptyMap();
    /**
     * How many unfinished items one {@link #speedupPrice} finishes instantly.
     */
    @NotNull
    private BigNumber speedupQuantity = new BigNumber(1);

    @AssertTrue(message = "ingredients must be positive")
    public boolean isIngredientsPositive() {
        return ingredients == null || ingredients.values().stream()
                .allMatch(quantity -> quantity == null || quantity.greaterThan(BigNumber.ZERO));
    }

    @AssertTrue(message = "speedupPrice must be positive")
    public boolean isSpeedupPricePositive() {
        return speedupPrice == null || speedupPrice.values().stream()
                .allMatch(quantity -> quantity == null || quantity.greaterThan(BigNumber.ZERO));
    }

    @AssertTrue(message = "speedupQuantity must be positive")
    public boolean isSpeedupQuantityPositive() {
        return speedupQuantity == null || speedupQuantity.greaterThan(BigNumber.ZERO);
    }

}
