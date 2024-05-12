package org.matswuuu.structures;

import org.bukkit.*;
import ru.cristalix.core.map.LoadedMap;

import java.util.*;

public record WorldData(String worldName,
                        String localizedName,
                        int beesRequired,
                        Map<UUID, Structure> structures,
                        LoadedMap<World> map) {

    public World getWorld() {
        return map.getWorld();
    }

}
