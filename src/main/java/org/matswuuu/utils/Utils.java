package org.matswuuu.utils;

import lombok.val;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import ru.cristalix.wada.util.ModTransfer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Utils {
    static {
        ModTransfer.registerChannel("beeswarm:notice", (p, data) -> {
            Anime.killboardMessage(p, data.readString());
        });
    }

    public static List<Location> getVolume(Location loc1, Location loc2) {
        World world = loc1.getWorld();

        int topX = Math.max(loc1.getBlockX(), loc2.getBlockX());
        int botX = Math.min(loc1.getBlockX(), loc2.getBlockX());

        int topY = Math.max(loc1.getBlockY(), loc2.getBlockY());
        int botY = Math.min(loc1.getBlockY(), loc2.getBlockY());

        int topZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());
        int botZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());

        List<Location> volume = new ArrayList<>();
        for (int x = botX; x <= topX; x++) {
            for (int y = botY; y <= topY; y++) {
                for (int z = botZ; z <= topZ; z++) {
                    volume.add(new Location(world, x, y, z));
                }
            }
        }

        return volume;
    }

    public static String toBeautiful(long num) {
        return String
                .format(Locale.US, "%,d", num)
                .replaceAll("\\.", " ");
    }
}
