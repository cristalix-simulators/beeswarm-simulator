package dev.matswuuu.beeswarm.data.stat;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class Stat {

    String name;
    float value;
    float defaultValue;
    boolean countable;

}