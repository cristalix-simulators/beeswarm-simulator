package org.matswuuu.world;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.*;
import ru.cristalix.core.map.LoadedMap;

public record WorldData(String worldName,
                        String localizedName,
                        int beesRequired,
                        LoadedMap<World> map) {

    public World getWorld() {
        return map.getWorld();
    }

}