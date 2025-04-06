package dev.matswuuu.beeswarm.structure.blender;

import java.time.Duration;
import java.util.Map;

public record CraftingItem(String itemName,
                           Duration craftTime,
                           Map<String, Long> ingredients) {

}
