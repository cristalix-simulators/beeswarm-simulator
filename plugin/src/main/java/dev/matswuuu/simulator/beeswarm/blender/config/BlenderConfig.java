package dev.matswuuu.simulator.beeswarm.blender.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The items the blender crafts, in the order the blender menu lists them, see {@link BlenderRecipe}.
 */
@Data
public class BlenderConfig {

    @NotEmpty
    private List<@Valid @NotNull BlenderRecipe> recipes;

    @AssertTrue(message = "Recipe item names must be unique")
    public boolean isItemNamesUnique() {
        if (recipes == null) return true;

        return recipes.stream()
                .filter(Objects::nonNull)
                .map(BlenderRecipe::getItemName)
                .distinct()
                .count() == recipes.stream().filter(Objects::nonNull).count();
    }

}
