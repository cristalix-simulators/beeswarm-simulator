package org.matswuuu.world;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.*;
import org.springframework.data.mongodb.core.mapping.Field;
import ru.cristalix.core.map.LoadedMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class WorldData {

    String worldName;
    String localizedName;
    int beesRequired;

    @NonFinal
    LoadedMap<World> map;

    public World getWorld() {
        return map.getWorld();
    }

}