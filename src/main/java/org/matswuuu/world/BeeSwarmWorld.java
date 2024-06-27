package org.matswuuu.world;

import dev.matswuuu.world.GameWorld;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.*;
import ru.cristalix.core.map.LoadedMap;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeSwarmWorld extends GameWorld {

    String localizedName;
    int beesRequired;

    public BeeSwarmWorld(LoadedMap<World> map, String localizedName,
                         int beesRequired) {
        super(map);
        this.localizedName = localizedName;
        this.beesRequired = beesRequired;
    }

}