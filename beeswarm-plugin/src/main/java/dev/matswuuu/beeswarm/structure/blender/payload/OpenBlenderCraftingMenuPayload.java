package dev.matswuuu.beeswarm.structure.blender.payload;

import dev.matswuuu.beeswarm.data.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import lombok.Value;

@Value
public class OpenBlenderCraftingMenuPayload {

    String structureName;
    BlenderItem blenderItem;
    BlenderRecipe blenderRecipe;

}
