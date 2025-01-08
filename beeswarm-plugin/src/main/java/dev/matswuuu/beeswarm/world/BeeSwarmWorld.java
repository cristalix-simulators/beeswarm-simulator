package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String mapName;
    String name;
    String localizedName;
    String description;
    int beesRequired;

    public BeeSwarmWorld(String mapName, String name, int beesRequired) {
        this.mapName = mapName;
        this.name = name;
        this.localizedName = I18NPattern.WORLD_LOCALIZED_NAME_PATTERN.formatted(name);
        this.beesRequired = beesRequired;
        this.description = beesRequired > 0 ?
                I18n.of("beeswarm.world.screen.accessible-from", beesRequired) : "beeswarm.world.screen.accessible-for-all";
    }

}