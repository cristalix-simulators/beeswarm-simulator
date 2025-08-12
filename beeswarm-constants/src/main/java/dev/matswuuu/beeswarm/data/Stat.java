package dev.matswuuu.beeswarm.data;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Builder;
import lombok.Value;
import lombok.val;

@Builder
@Value
public class Stat {

    String name;
    float value;
    float defaultValue;
    boolean countable;

}