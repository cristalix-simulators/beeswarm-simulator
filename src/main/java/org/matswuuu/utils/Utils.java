package org.matswuuu.utils;

import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.matswuuu.item.AbstractItem;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.*;

public class Utils {
    private static final NavigableMap<Long, String> suffixes = new TreeMap<>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
    }};

    public static List<Location> getVolume(Location loc1, Location loc2) {
        val world = loc1.getWorld();

        val topX = Math.max(loc1.getBlockX(), loc2.getBlockX());
        val botX = Math.min(loc1.getBlockX(), loc2.getBlockX());

        val topY = Math.max(loc1.getBlockY(), loc2.getBlockY());
        val botY = Math.min(loc1.getBlockY(), loc2.getBlockY());

        val topZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());
        val botZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());

        val volume = new ArrayList<Location>();
        for (int x = botX; x <= topX; x++) {
            for (int y = botY; y <= topY; y++) {
                for (int z = botZ; z <= topZ; z++) {
                    volume.add(new Location(world, x, y, z));
                }
            }
        }

        return volume;
    }

    public static String format(double v) {
        val value = (long) v;
        if (value < 1_000) return String.valueOf(value);

        val entry = suffixes.floorEntry(value);
        val divideBy = entry.getKey();
        val suffix = entry.getValue();

        val truncated = value / (divideBy / 10);
        val hasDecimal = truncated < 100 && (truncated / 10d) != ((double) truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public static String formatTime(double v) {
        return v / 60 + "мин.";
    }
}
