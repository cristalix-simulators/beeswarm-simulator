package dev.matswuuu.beeswarm.data.bee;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class BeeData {

    String name;
    int level;
    long bond;
    boolean gifted;

}
