package org.matswuuu.world;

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