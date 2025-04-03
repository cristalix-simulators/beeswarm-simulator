package dev.matswuuu.beeswarm.mod.structure.blender.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.List;
import java.util.Map;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class CraftingItemData {

    String itemName;
    long craftingTime;
    Map<String, Long> ingredients;
    List<String> characteristics;

}
