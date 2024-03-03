package org.matswuuu.hive.slot;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.structures.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
public class Slot {
    private final UUID uuid;
    private final Location loc;

    public Slot(UUID uuid, double x, double y, double z) {
        this.uuid = uuid;
        this.loc = new Location(Worlds.START.getWorld(), x, y, z);
    }
}
