package dev.matswuuu.beeswarm.data.structure.blender;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderRecipe {

    String itemName;
    Duration craftTime;
    Map<String, Long> ingredients;

}
