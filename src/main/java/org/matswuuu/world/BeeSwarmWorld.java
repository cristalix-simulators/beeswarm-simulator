package org.matswuuu.world;

import lombok.*;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String name;
    String localizedName;
    int beesRequired;

}