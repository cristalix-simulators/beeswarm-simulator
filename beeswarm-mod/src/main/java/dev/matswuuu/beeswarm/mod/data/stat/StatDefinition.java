package dev.matswuuu.beeswarm.mod.data.stat;

import lombok.Value;
import lombok.experimental.SuperBuilder;

@Value
public class StatDefinition {

    String name;
    float defaultValue;
    boolean countable;

}
