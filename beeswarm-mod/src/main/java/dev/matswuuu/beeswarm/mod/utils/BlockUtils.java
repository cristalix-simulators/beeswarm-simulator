package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@UtilityClass
public class BlockUtils {

    public Collection<V3> getVolume(V3 loc1, V3 loc2) {
        val topX = Math.max(loc1.getX(), loc2.getX());
        val botX = Math.min(loc1.getX(), loc2.getX());

        val topY = Math.max(loc1.getY(), loc2.getY());
        val botY = Math.min(loc1.getY(), loc2.getY());

        val topZ = Math.max(loc1.getZ(), loc2.getZ());
        val botZ = Math.min(loc1.getZ(), loc2.getZ());

        val volume = new ArrayList<V3>();
        for (double x = botX; x <= topX; x++)
            for (double y = botY; y <= topY; y++)
                for (double z = botZ; z <= topZ; z++)
                    volume.add(new V3(x, y, z));

        return volume;
    }
    
    public Collection<V3> getCylVolume(V3 mid, int radius, int height) {
        val blocks = new HashSet<V3>();
        val squaredRadius = radius * radius;

        for (double x = -radius; x <= radius; x++) {
            for (double y = -height; y <= height; y++) {
                for (double z = -radius; z <= radius; z++) {
                    val b = mid.add(x, y, z);
                    if (mid.squaredDistance(b) <= squaredRadius)
                        blocks.add(b);
                }
            }
        }

        return blocks;
    }
    
}
