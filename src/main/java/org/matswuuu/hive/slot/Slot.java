package org.matswuuu.hive.slot;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.utils.Worlds;
import org.matswuuu.bee.Bee;
import org.matswuuu.bee.BeeType;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
public class Slot {
    private final UUID uuid;
    private final Location loc;
    private final UUID playerUUID;

    public Slot(UUID uuid, double x, double y, double z, UUID playerUUID) {
        this.uuid = uuid;
        this.loc = new Location(Worlds.START.getWorld(), x, y, z);
        this.playerUUID = playerUUID;
        new Bee(uuid, User.getUser(Bukkit.getPlayer(playerUUID)), BeeType.BASIC);

        new ModTransfer()
                .writeUUID(uuid)
                .writeDouble(loc.getX())
                .writeDouble(loc.getY())
                .writeDouble(loc.getZ())
                .send("beeswarm:create_slot", Bukkit.getPlayer(playerUUID));
    }
}
