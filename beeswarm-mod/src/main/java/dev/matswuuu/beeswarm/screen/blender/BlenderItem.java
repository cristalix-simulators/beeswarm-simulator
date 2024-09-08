package dev.matswuuu.beeswarm.screen.blender;

import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class BlenderItem {

    String itemName;
    Map<String, Long> itemPrice;

}
