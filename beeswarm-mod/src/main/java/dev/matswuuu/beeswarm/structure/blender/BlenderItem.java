package dev.matswuuu.beeswarm.structure.blender;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BlenderItem {

    String name;
    String localizedName;
    String description;
    Map<String, Integer> cost;

    @NonFinal
    int max;

}
