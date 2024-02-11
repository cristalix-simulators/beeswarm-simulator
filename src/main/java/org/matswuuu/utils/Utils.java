package org.matswuuu.utils;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.*;

public class Utils {
    private static final NavigableMap<Long, String> suffixes = new TreeMap<Long, String>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
    }};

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

    public static String format(long value) {
        if (value == Long.MIN_VALUE) return format(Long.MIN_VALUE + 1);
        if (value < 0) return "-" + format(-value);
        if (value < 1000) return Long.toString(value);

        Map.Entry<Long, String> e = suffixes.floorEntry(value);
        long divideBy = e.getKey();
        String suffix = e.getValue();

        long truncated = value / (divideBy / 10);
        boolean hasDecimal = truncated < 100 && (truncated / 10d) != ((double) truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }
}
