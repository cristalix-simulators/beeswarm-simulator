package dev.matswuuu.beeswarm.mod.data.stat;

import lombok.Value;

@Value
public class StatDefinition {

    String name;
    float defaultValue;
    boolean countable;

}
