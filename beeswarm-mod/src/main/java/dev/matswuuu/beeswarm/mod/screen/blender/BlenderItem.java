package dev.matswuuu.beeswarm.mod.screen.blender;

import lombok.Value;

import java.util.Map;

@Value
public class BlenderItem {

    String itemName;
    Map<String, Long> itemPrice;

}
