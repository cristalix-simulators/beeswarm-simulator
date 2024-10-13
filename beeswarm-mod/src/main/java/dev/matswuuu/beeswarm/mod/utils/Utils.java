package dev.matswuuu.beeswarm.mod.utils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Utils {

    Map<String, Long> commandsCooldown = new HashMap<>();

    private final NavigableMap<Long, String> suffixes = new TreeMap<Long, String>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
    }};

    public String formatNumber(double v) {
        val value = (long) v;
        if (value < 1_000) return String.valueOf(value);

        val entry = suffixes.floorEntry(value);
        val divideBy = entry.getKey();
        val suffix = entry.getValue();

        val truncated = value / (divideBy / 10);
        val hasDecimal = truncated < 100 && (truncated / 10d) != (truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public List<V3> getVolume(V3 loc1, V3 loc2) {
        val x1 = loc1.getX();
        val z1 = loc1.getZ();
        val y1 = loc1.getY();
        val y2 = loc2.getY();
        val x2 = loc2.getX();
        val z2 = loc2.getZ();

        val topX = Math.max(x1, x2);
        val botX = Math.min(x1, x2);

        val topY = Math.max(y1, y2);
        val botY = Math.min(y1, y2);

        val topZ = Math.max(z1, z2);
        val botZ = Math.min(z1, z2);

        val volume = new ArrayList<V3>();
        for (double x = botX; x <= topX; x++)
            for (double y = botY; y <= topY; y++)
                for (double z = botZ; z <= topZ; z++)
                    volume.add(new V3(x, y, z));

        return volume;
    }

    public List<V3> getOutVolume(V3 loc1, V3 loc2) {
        val x1 = loc1.getX();
        val z1 = loc1.getZ();
        val y1 = loc1.getY();
        val y2 = loc2.getY();
        val x2 = loc2.getX();
        val z2 = loc2.getZ();

        val topX = Math.max(x1, x2);
        val botX = Math.min(x1, x2);

        val topY = Math.max(y1, y2);
        val botY = Math.min(y1, y2);

        val topZ = Math.max(z1, z2);
        val botZ = Math.min(z1, z2);

        val volume = new ArrayList<V3>();
        for (double x = botX; x <= topX; x++)
            for (double y = botY; y <= topY; y++)
                for (double z = botZ; z <= topZ; z++) {
                    if ((x == x1) || (x == x2) || (z == z1) || (z == z2))
                        volume.add(new V3(x, y, z));
                }

        return volume;
    }

    public List<V3> getInnerVolume(V3 loc1, V3 loc2) {
        val x1 = loc1.getX();
        val z1 = loc1.getZ();
        val y1 = loc1.getY();
        val y2 = loc2.getY();
        val x2 = loc2.getX();
        val z2 = loc2.getZ();

        val topX = Math.max(x1, x2);
        val botX = Math.min(x1, x2);

        val topY = Math.max(y1, y2);
        val botY = Math.min(y1, y2);

        val topZ = Math.max(z1, z2);
        val botZ = Math.min(z1, z2);

        val volume = new ArrayList<V3>();
        for (double x = botX; x <= topX; x++)
            for (double y = botY; y <= topY; y++)
                for (double z = botZ; z <= topZ; z++) {
                    if ((x != x1) && (x != x2) && (z != z1) && (z != z2))
                        volume.add(new V3(x, y, z));
                }

        return volume;
    }

}
