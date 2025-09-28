package dev.matswuuu.beeswarm.structure.blender.payload;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class OpenBlenderChoiceMenuPayload {

    String structureName;
    List<BlenderRecipe> recipes;
    Map<String, AbstractItem> craftingItems;
    Map<String, AbstractItem> playerItems;

}
