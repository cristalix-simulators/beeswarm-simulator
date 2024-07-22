package dev.matswuuu.beeswarm.world;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String name;
    String localizedName;
    int beesRequired;

}