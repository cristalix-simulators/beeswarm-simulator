package dev.matswuuu.beeswarm.mod;

import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Value
public class BlenderItemDefinition {

    String itemName;
    Map<String, Long> ingredients;
    long craftingTime;

}
