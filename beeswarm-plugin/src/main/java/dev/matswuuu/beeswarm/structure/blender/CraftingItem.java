package dev.matswuuu.beeswarm.structure.blender;

import lombok.Value;

import java.util.List;
import java.util.Map;

public record CraftingItem(String name,
                           List<String> characteristics,
                           Map<String, Integer> price) {

}
