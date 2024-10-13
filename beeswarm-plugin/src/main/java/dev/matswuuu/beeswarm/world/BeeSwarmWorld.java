package dev.matswuuu.beeswarm.world;

import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BeeSwarmWorld {

    String name;
    String localizedName;
    String description;
    int beesRequired;

    public BeeSwarmWorld(String name, String localizedName, int beesRequired) {
        this.name = name;
        this.localizedName = localizedName;
        this.beesRequired = beesRequired;
        this.description = beesRequired > 0 ?
                I18n.of("beeswarm.world.screen.accessible-from", beesRequired) : "beeswarm.world.screen.accessible-for-all";
    }

}