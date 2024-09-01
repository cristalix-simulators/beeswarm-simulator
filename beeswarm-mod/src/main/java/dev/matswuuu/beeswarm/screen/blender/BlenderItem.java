package dev.matswuuu.beeswarm.screen.blender;

import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;

@Value
public class BlenderItem {

    String itemName;
    List<String> characteristics;
    Map<String, Integer> itemPrice;

}
