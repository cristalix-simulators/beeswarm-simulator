package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String mapName;
    String name;
    int beesRequired;

}