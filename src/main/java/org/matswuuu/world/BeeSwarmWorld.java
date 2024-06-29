package org.matswuuu.world;

import dev.matswuuu.world.GameWorld;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String name;
    String localizedName;
    int beesRequired;

}